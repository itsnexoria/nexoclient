package net.nexoria.client.setting;
import com.google.gson.JsonElement;
public abstract class Setting { public final String name; public Setting(String n){name=n;} public abstract JsonElement toJson(); public abstract void fromJson(JsonElement e); public abstract void reset(); }
