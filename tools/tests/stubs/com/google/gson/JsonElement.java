package com.google.gson;
public abstract class JsonElement { public boolean isJsonPrimitive(){return false;} public JsonPrimitive getAsJsonPrimitive(){return null;} public int getAsInt(){return 0;} }
