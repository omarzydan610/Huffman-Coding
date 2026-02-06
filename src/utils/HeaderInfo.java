package utils;

import java.util.LinkedHashMap;
import java.util.Map;

public class HeaderInfo {
  public Map<ByteArrayWrapper, Long> frequencies = new LinkedHashMap<>();
  public int groupSize;
  public int entryCount;
  public int lastEntrySize;
  public int paddingBits;
  public long totalHeaderSize;

  public HeaderInfo(Map<ByteArrayWrapper, Long> frequencies, int groupSize, int entryCount, int lastEntrySize, int paddingBits) {
    this.frequencies = frequencies;
    this.groupSize = groupSize;
    this.entryCount = entryCount;
    this.lastEntrySize = lastEntrySize;
    this.paddingBits = paddingBits;
    // Calculate total header size:
    // - groupSize: 4 bytes (int)
    // - entryCount: 4 bytes (int)
    // - lastEntrySize: 2 bytes (short)
    // - paddingBits: 1 byte (byte)
    // - Frequency dictionary:
    // - (entryCount - 1) entries of groupSize + 8 bytes each
    // - 1 last entry of lastEntrySize + 8 bytes
    long metadataSize = 4 + 4 + 2 + 1; // 11 bytes
    long dictSize = (long) (entryCount - 1) * (groupSize + 8) + (lastEntrySize + 8);
    this.totalHeaderSize = metadataSize + dictSize;
  }
}
