package com.google.gson;
public class JsonPrimitive extends JsonElement { final Number n; public JsonPrimitive(Number n){this.n=n;} public boolean isJsonPrimitive(){return true;} public JsonPrimitive getAsJsonPrimitive(){return this;} public boolean isNumber(){return true;} public int getAsInt(){return n.intValue();} }
