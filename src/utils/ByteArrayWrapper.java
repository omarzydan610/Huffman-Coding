package utils;

public class ByteArrayWrapper {
  byte[] data;
  int hash;

  public ByteArrayWrapper(byte[] data) {
    this.data = data;
    this.hash = java.util.Arrays.hashCode(data);
  }

  public byte[] getData() {
    return data;
  }

  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (!(obj instanceof ByteArrayWrapper))
      return false;
    return java.util.Arrays.equals(data, ((ByteArrayWrapper) obj).data);
  }

  @Override
  public int hashCode() {
    return hash;
  }
}
