package career.system.aru.DataObjects;

// SID: 2408313
// A learning resource from the Resources table.
public class Resource {

    private final int resourceId;
    private final String title;
    private final String resourceType;
    private final String url;
    private final String description;

    public Resource(int resourceId, String title, String resourceType, String url, String description) {
        this.resourceId = resourceId;
        this.title = title;
        this.resourceType = resourceType;
        this.url = url;
        this.description = description;
    }

    public int getResourceId() {
        return resourceId;
    }

    public String getTitle() {
        return title;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }
}
