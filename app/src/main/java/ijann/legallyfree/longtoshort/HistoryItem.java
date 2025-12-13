package ijann.legallyfree.longtoshort;

public class HistoryItem {
    private long id;
    private String originalUrl;
    private String shortUrl;
    private String service;
    private long timestamp;

    public HistoryItem(long id, String originalUrl, String shortUrl, String service, long timestamp) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.shortUrl = shortUrl;
        this.service = service;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortUrl() { return shortUrl; }
    public String getService() { return service; }
    public long getTimestamp() { return timestamp; }
}
