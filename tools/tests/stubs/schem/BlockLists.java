package net.nexoria.client.core;
import net.minecraft.world.level.block.Block;
public class BlockLists { public static Block parse(String t){ t=t.trim(); if(t.equals("minecraft:air")) return null; return new Block(t);} }
