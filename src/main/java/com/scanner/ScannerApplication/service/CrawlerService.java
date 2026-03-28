package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.*;
import com.scanner.ScannerApplication.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrawlerService {

    private final ScanTaskRepository scanTaskRepository;
    private final DiscoveredPageRepository discoveredPageRepository;
    private final StorageService storageService;
    private final ScannerService scannerService;
    private final TargetService targetService;
    private final PatternService patternService;
    private final IncidentService incidentService;

    private static final int TIMEOUT = 10000;
    private static final Set<String> VISITED_URLS = Collections.synchronizedSet(new HashSet<>());

    @Transactional
    public ScanTask startScan(String startUrl, String keyword, int depth, Long scannerId) {
        // Валидация глубины
        if (depth < 2 || depth > 5) {
            throw new IllegalArgumentException("Глубина должна быть от 2 до 5");
        }

        // Нормализация URL
        String normalizedUrl = normalizeUrl(startUrl);
        String baseDomain = extractBaseDomain(normalizedUrl);

        // Создаём или находим Target
        Target target = targetService.findOrCreateByUrl(baseDomain);

        // Создаём или находим Pattern
        Pattern pattern = patternService.findOrCreateByKeyword(keyword);

        // Получаем Scanner
        Scanner scanner = scannerService.findById(scannerId);

        // Создаём задачу
        ScanTask task = new ScanTask();
        task.setScanner(scanner);
        task.setTarget(target);
        task.setPattern(pattern);
        task.setStartUrl(normalizedUrl);
        task.setDepth(depth);
        task.setStatus(ScanTask.TaskStatus.RUNNING);
        task.setStartedAt(java.time.LocalDateTime.now());
        task = scanTaskRepository.save(task);

        // Запускаем в отдельном потоке
        final ScanTask finalTask = task;
        new Thread(() -> crawl(finalTask, normalizedUrl, baseDomain, depth, keyword)).start();

        return task;
    }

    private void crawl(ScanTask task, String url, String baseDomain, int maxDepth, String keyword) {
        try {
            AtomicInteger pagesScanned = new AtomicInteger(0);
            AtomicInteger pagesWithMatches = new AtomicInteger(0);

            VISITED_URLS.clear();
            crawlRecursive(task, url, baseDomain, 0, maxDepth, keyword, pagesScanned, pagesWithMatches);

            task.setPagesScanned(pagesScanned.get());
            task.setPagesWithMatches(pagesWithMatches.get());
            task.setStatus(ScanTask.TaskStatus.COMPLETED);
            task.setCompletedAt(java.time.LocalDateTime.now());
            scanTaskRepository.save(task);

            log.info("Сканирование завершено. Страниц: {}, Найдено: {}", pagesScanned.get(), pagesWithMatches.get());

        } catch (Exception e) {
            log.error("Ошибка сканирования", e);
            task.setStatus(ScanTask.TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            scanTaskRepository.save(task);
        }
    }

    private void crawlRecursive(ScanTask task, String url, String baseDomain,
                                int currentDepth, int maxDepth, String keyword,
                                AtomicInteger pagesScanned, AtomicInteger pagesWithMatches) {

        if (currentDepth >= maxDepth) return;

        String normalizedUrl = normalizeUrl(url);
        if (VISITED_URLS.contains(normalizedUrl)) return;
        if (!isSameDomain(normalizedUrl, baseDomain)) return;

        VISITED_URLS.add(normalizedUrl);

        try {
            log.info("Сканируем [глубина {}]: {}", currentDepth, normalizedUrl);

            PageData pageData = fetchPage(normalizedUrl);
            if (pageData == null || pageData.content == null) return;

            StorageLocation storage = storageService.getPrimaryStorage();
            String localPath = savePageToStorage(storage, task.getId().toString(), normalizedUrl, pageData.content);

            boolean hasKeyword = pageData.content.toLowerCase().contains(keyword.toLowerCase());

            DiscoveredPage discoveredPage = new DiscoveredPage();
            discoveredPage.setScanTask(task);
            discoveredPage.setStorage(storage);
            discoveredPage.setUrl(normalizedUrl);
            discoveredPage.setDepth(currentDepth);
            discoveredPage.setHasKeyword(hasKeyword);
            discoveredPage.setLocalPath(localPath);
            discoveredPage.setResponseCode(pageData.responseCode);
            discoveredPage.setContentType(pageData.contentType);
            discoveredPage.setContentLength(pageData.content != null ? (long) pageData.content.length() : 0L);

            if (pageData.document != null) {
                discoveredPage.setTitle(pageData.document.title());
            }

            discoveredPageRepository.save(discoveredPage);
            pagesScanned.incrementAndGet();

            if (hasKeyword) {
                pagesWithMatches.incrementAndGet();
                createIncident(task, normalizedUrl, keyword);
                log.info("🔍 КЛЮЧЕВОЕ СЛОВО НАЙДЕНО: {}", normalizedUrl);
            }

            // Парсим ссылки
            if (currentDepth + 1 < maxDepth && pageData.document != null) {
                Elements links = pageData.document.select("a[href]");
                for (Element link : links) {
                    String href = link.attr("abs:href");
                    if (href != null && !href.isEmpty()) {
                        crawlRecursive(task, href, baseDomain, currentDepth + 1,
                                maxDepth, keyword, pagesScanned, pagesWithMatches);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Ошибка при {}: {}", normalizedUrl, e.getMessage());
        }
    }

    private PageData fetchPage(String urlString) {
        PageData pageData = new PageData();

        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT);
            connection.setReadTimeout(TIMEOUT);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; ScannerBot/1.0)");
            connection.setInstanceFollowRedirects(true);

            pageData.responseCode = connection.getResponseCode();
            if (pageData.responseCode != HttpURLConnection.HTTP_OK) return null;

            pageData.contentType = connection.getContentType();

            String contentEncoding = connection.getHeaderField("Content-Encoding");
            InputStream inputStream = connection.getInputStream();

            if ("gzip".equalsIgnoreCase(contentEncoding)) {
                inputStream = new GZIPInputStream(inputStream);
            }

            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }

            pageData.content = content.toString();

            try {
                pageData.document = Jsoup.parse(pageData.content, urlString);
            } catch (Exception e) {
                // Не HTML
            }

            connection.disconnect();
            return pageData;

        } catch (Exception e) {
            log.error("Ошибка загрузки {}: {}", urlString, e.getMessage());
            return null;
        }
    }

    private String savePageToStorage(StorageLocation storage, String taskId, String url, String content) {
        try {
            String safeFileName = URLEncoder.encode(url, "UTF-8").replace("+", "%20");
            if (safeFileName.length() > 200) {
                safeFileName = safeFileName.substring(0, 200) + ".html";
            } else {
                safeFileName = safeFileName + ".html";
            }

            Path taskDir = Paths.get(storage.getPath(), "tasks", taskId);
            Files.createDirectories(taskDir);

            Path filePath = taskDir.resolve(safeFileName);
            Files.writeString(filePath, content);

            long fileSize = content.getBytes().length;
            storage.setUsedSpaceBytes(storage.getUsedSpaceBytes() + fileSize);
            storageService.update(storage.getId(), storage);

            return filePath.toString();

        } catch (Exception e) {
            log.error("Ошибка сохранения: {}", e.getMessage());
            return null;
        }
    }

    private void createIncident(ScanTask task, String url, String keyword) {
        Incident incident = new Incident();
        incident.setTitle("Найдено ключевое слово: " + keyword);
        incident.setDescription("Ключевое слово '" + keyword + "' найдено на странице: " + url +
                "\nЗадача: " + task.getId() + "\nЦель: " + task.getTarget().getUrl());
        incident.setSeverity(Incident.Severity.MEDIUM);
        incident.setStatus(Incident.IncidentStatus.NEW);
        incidentService.create(incident);
    }

    private String normalizeUrl(String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
        }
        return url;
    }

    private String extractBaseDomain(String url) {
        try {
            URI uri = new URI(url);
            return uri.getHost();
        } catch (Exception e) {
            return url;
        }
    }

    private boolean isSameDomain(String url, String baseDomain) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host == null) return false;
            return host.equals(baseDomain) || host.endsWith("." + baseDomain);
        } catch (Exception e) {
            return false;
        }
    }

    public ScanTask getTaskStatus(Long taskId) {
        return scanTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public List<DiscoveredPage> getTaskResults(Long taskId) {
        return discoveredPageRepository.findByScanTaskId(taskId);
    }

    public List<DiscoveredPage> getTaskResultsWithKeyword(Long taskId) {
        return discoveredPageRepository.findByScanTaskIdAndHasKeywordTrue(taskId);
    }

    private static class PageData {
        String content;
        Document document;
        int responseCode;
        String contentType;
    }
}