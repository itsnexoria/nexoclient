package net.minecraft.core;
public class BlockPos { final int x,y,z; public BlockPos(int x,int y,int z){this.x=x;this.y=y;this.z=z;}
  public int getX(){return x;} public int getY(){return y;} public int getZ(){return z;}
  public BlockPos offset(int a,int b,int c){return new BlockPos(x+a,y+b,z+c);} public BlockPos above(){return offset(0,1,0);} public BlockPos above(int n){return offset(0,n,0);} public BlockPos below(){return offset(0,-1,0);}
  public long asLong(){ return ((long)(x & 0x3FFFFFF) << 38) | ((long)(z & 0x3FFFFFF) << 12) | (y & 0xFFF); }
  public boolean equals(Object o){ return o instanceof BlockPos b && b.x==x && b.y==y && b.z==z; } public int hashCode(){return java.util.Objects.hash(x,y,z);} public String toString(){return x+","+y+","+z;} }
