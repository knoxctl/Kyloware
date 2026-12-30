package dev.kyloware.capes;

import net.minecraft.resources.Identifier;

import java.nio.file.Path;

public record CapeEntry(String name, Path path, Identifier textureId) {
}