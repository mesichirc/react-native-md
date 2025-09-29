package com.md;

public interface MDEventEmitter {
  void handleUrl(String url);

    void fetchMore();
    void handlePress(Integer url);

    void handleFile(String id);
}
