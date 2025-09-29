package com.md;

public class MsgID {
  public final static int PLAIN = 0;
  public final static int SYSTEM = 1;

  public final String id;
  public final int type;

  public MsgID(String id, int type) {
    this.id = id;
    this.type = type;
  }
}
