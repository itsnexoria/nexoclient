package net.minecraft.core;
import java.util.*;
public enum Direction { NORTH(0,-1), SOUTH(0,1), WEST(-1,0), EAST(1,0);
  final int x,z; Direction(int x,int z){this.x=x;this.z=z;} public int getStepX(){return x;} public int getStepZ(){return z;}
  public enum Plane implements Iterable<Direction> { HORIZONTAL; public Iterator<Direction> iterator(){ return Arrays.asList(Direction.values()).iterator(); } } }
