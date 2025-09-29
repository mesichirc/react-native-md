package com.md;

public class MetadataItem {
  public static class File {
    public final String id;
    public File(String id) {
      this.id = id;
    }
  }

  public static class Img {
    public final String url;
    public final int width;
    public final int height;

    public Img(String url, int width, int height) {
      this.url = url;
      this.width = width;
      this.height = height;
    }
  }
}
