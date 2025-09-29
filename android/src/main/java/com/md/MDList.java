package com.md;

public class MDList {
  static final int OL = 0;
  static final int UL = 1;
  int type;
  int start = 0;
  int count = 0;

  char mark;

  public MDList(int type, char mark) {
    this.type = type;
    this.mark = mark;
  }

  public void addItem() {
    count++;
  }

  public int getCount() {
    return this.start + count;
  }
}
