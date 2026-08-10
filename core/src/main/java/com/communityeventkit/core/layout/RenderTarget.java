package com.communityeventkit.core.layout;

/** Canvas the plan is laid out for. */
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
public record RenderTarget(String id, int width, int height) {

    public static final RenderTarget YOUTUBE = new RenderTarget("youtube", 1280, 720);
    public static final RenderTarget LINKEDIN = new RenderTarget("linkedin", 1584, 396);
    public static final RenderTarget INSTAGRAM_FEED = new RenderTarget("instagram-feed", 1080, 1080);
    public static final RenderTarget INSTAGRAM_STORY = new RenderTarget("instagram-story", 1080, 1920);

    @com.fasterxml.jackson.annotation.JsonIgnore
    public double aspectRatio() {
        return (double) width / height;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isPortrait() {
        return height > width;
    }
}
