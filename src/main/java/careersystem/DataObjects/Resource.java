package careersystem.DataObjects;

/**
 * A learning resource with a title and description represented as an object.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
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
