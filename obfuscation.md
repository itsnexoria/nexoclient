# Obfuscating the release jar

Fabric mods are plain jars, so anyone can unzip and read your `.class` files. Obfuscating raises the
bar; it does not stop a determined cracker, especially since Minecraft mods run unsandboxed.

## Quick option: ProGuard

Add to `build.gradle`:

```groovy
plugins {
	id 'com.guardsquare.proguard' version '7.5.0'
}

task obfuscate(type: proguard.gradle.ProGuardTask) {
	dependsOn remapJar
	injars remapJar.archiveFile
	outjars layout.buildDirectory.file("libs/${project.name}-${version}-obf.jar")
	libraryjars configurations.runtimeClasspath
	keep 'class net.fabricmc.** { *; }'
	keep 'class net.nexoria.client.NexoClient { *; }'
	keep 'class * extends net.nexoria.client.core.Module { <init>(); }'
	keepattributes 'Exceptions,InnerClasses,Signature,*Annotation*'
	dontwarn 'com.mojang.**'
}
```

Run `./gradlew obfuscate`, ship the `-obf.jar`. Missing `keep` rules are the #1 cause of a dev build that
works fine but crashes once obfuscated (usually mixins or reflection-based module loading).

## Also worth doing
- Put `License.API_URL` behind a simple string split/XOR so it is not sitting in plaintext in the jar.
- Strip or minimize debug logging that reveals module internals.
- Don't rely on obfuscation alone for the license check - the server-side verify call matters more,
  since the client-side gate can always be patched out locally.
