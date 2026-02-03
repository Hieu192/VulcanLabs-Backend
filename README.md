# Promotion Code Validation Solution

##  Problem Summary

Validate whether a promotion code is **eligible** for customer use by checking if it exists in **both** data sources:
- Campaign System (`campaign_codes.txt`)
- Membership System (`membership_codes.txt`)

### Constraints
- Code length: 1 to 5 characters
- Characters: lowercase English letters only (a-z)
- Files may contain millions of codes
- Files may not fit entirely into memory

---

##  1. Approach

### Core Idea: Direct Addressing with BitSet

Since promotion codes have a **strictly limited format** (only lowercase a-z, max 5 chars), we can:

1. **Map each code to a unique integer index** using base-26 encoding
2. **Use two BitSet objects** to track existence (1 bit per code)
3. **Check both BitSets** for validation

This avoids storing millions of strings in memory and provides **O(1) lookup time**.

### Why This Works

| Property | Value |
|----------|-------|
| Character set | 26 letters (a-z) |
| Max length | 5 characters |
| Total possible codes | 26¹ + 26² + 26³ + 26⁴ + 26⁵ = **12,356,630** |

Since the total number of possible codes is finite and small (~12.3 million), we can use **direct addressing** where each possible code has a dedicated bit in the BitSet.

---

##  2. Data Structures Used

### Primary Structures

| Structure | Purpose |
|-----------|---------|
| `BitSet campaignIndex` | Marks codes that exist in Campaign system |
| `BitSet membershipIndex` | Marks codes that exist in Membership system |

Each BitSet has capacity = 12,356,630 bits (all possible codes from length 1 to 5).

### Why BitSet over boolean[]?

| Data Structure | Memory per 12.3M elements |
|----------------|---------------------------|
| `boolean[]` | ~12 MB (1 byte per element) |
| `BitSet` | **~1.5 MB** (1 bit per element) |

BitSet uses **8x less memory** than boolean arrays.

### Auxiliary Structures

| Structure | Purpose |
|-----------|---------|
| `BufferedReader` | Stream-reads files line by line (memory efficient) |

---

##  3. How Code → Index Mapping Works

The conversion happens in two steps:

### Step 1: Calculate Offset by Length

All codes of shorter length come first:
- 1-char codes: indices 0 to 25 (26 codes)
- 2-char codes: indices 26 to 701 (26^2 = 676 codes)
- 3-char codes: indices 702 to 18,277 (26^3 = 17,576 codes)
- 4-char codes: indices 18,278 to 475253 (26^4 = 456976 codes)
- 5-char codes: indices 475254 to 12,356,630 (26^5 = 11,881,376 codes)

```java
int offset = 0;
for (int i = 1; i < len; i++) {
    offset += Math.pow(26, i);
}
```

### Step 2: Base-26 Conversion

Each character is treated as a digit in base-26:
- `a` = 0, `b` = 1, ..., `z` = 25

```java
int value = 0;
for (char c : code.toCharArray()) {
    value = value * 26 + (c - 'a');
}
```

### Example

For code `"abc"`:
- Length = 3, so offset = 26¹ + 26² = 702
- Value = 0×26² + 1×26 + 2 = 28
- **Final index = 702 + 28 = 730**

This guarantees **no collisions** — every code maps to a unique index.

---

##  4. Performance Considerations

### Time Complexity

| Phase | Operation | Complexity |
|-------|-----------|------------|
| **Initialization** | Read campaign file | O(N) |
| | Read membership file | O(M) |
| **Validation** | Check single code | **O(1)** |

Where N and M are the number of codes in each file.

### Space Complexity

| Resource | Size |
|----------|------|
| Each BitSet | ~1.5 MB |
| Total memory | **~3 MB (fixed)** |

Memory is **constant** regardless of actual file size — much more efficient than storing strings.

### Comparison with Alternatives

| Approach | Lookup Time | Memory Usage |
|----------|-------------|--------------|
| **BitSet** | O(1) | **~3 MB fixed** |
| boolean[] arrays | O(1) | ~24 MB fixed |
| HashSet\<String\> | O(1) average | Grows with data (~100+ MB for 1M strings) |
| TreeSet\<String\> | O(log n) | Grows with data |
| Linear Search in List | O(n) | Grows with data |

---

##  5. Trade-offs

### Advantages

| Benefit | Explanation |
|---------|-------------|
| Very fast lookup | Direct bit access O(1) |
| Minimal memory | Only ~3 MB total for all possible codes |
| Predictable memory | Fixed size regardless of input |
| Handles huge files | Stream processing without full load |
| No hash collisions | Perfect hashing for our constraint |

### Disadvantages

| Limitation | Explanation |
|------------|-------------|
| Less flexible | Only works for codes with a-z, length 1-5 |
| Cannot enumerate | Can only check existence, not list all codes |

---

##  6. Source Code

### Project Structure

```
VulcanLabs/
├── src/
│   ├── Main.java              # Entry point
│   ├── PromoCodeValidator.java # Main validation logic
│   ├── TotalIndex.java        # Index calculation utility
│   └── CodeGenerator.java     # Test data generator
├── campaign_codes.txt         # Campaign system codes
├── membership_codes.txt       # Membership system codes
└── README.md                  # This file
```

### Core Classes

#### `TotalIndex.java` - Index Calculator
```java
public class TotalIndex {
    public static final int TOTAL_SIZE = calculateTotalSize();

    private static int calculateTotalSize() {
        int total = 0;
        for (int i = 1; i <= 5; i++) {
            total += Math.pow(26, i);
        }
        return total;
    }

    public static int getIndex(String code) {
        int len = code.length();
        int offset = 0;
        for (int i = 1; i < len; i++) {
            offset += Math.pow(26, i);
        }
        int value = 0;
        for (char c : code.toCharArray()) {
            value = value * 26 + (c - 'a');
        }
        return offset + value;
    }
}
```

#### `PromoCodeValidator.java` - Main Validator
```java
import java.util.BitSet;

public class PromoCodeValidator {
    private final BitSet campaignIndex;
    private final BitSet membershipIndex;

    public PromoCodeValidator(String campaignFile, String membershipFile) throws IOException {
        campaignIndex = new BitSet(TotalIndex.TOTAL_SIZE);
        membershipIndex = new BitSet(TotalIndex.TOTAL_SIZE);
        loadFile(campaignFile, campaignIndex);
        loadFile(membershipFile, membershipIndex);
    }

    private void loadFile(String path, BitSet bitSet) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String code = line.trim();
                if (!code.isEmpty()) {
                    int idx = TotalIndex.getIndex(code);
                    bitSet.set(idx);
                }
            }
        }
    }

    private boolean isValidCode(String code) {
        if (code == null || code.isEmpty() || code.length() > 5) {
            return false;
        }
        for (char c : code.toCharArray()) {
            if (c < 'a' || c > 'z') {
                return false;
            }
        }
        return true;
    }

    public boolean isEligible(String code) {
        if (!isValidCode(code)) {
            return false;
        }
        int idx = TotalIndex.getIndex(code);
        return campaignIndex.get(idx) && membershipIndex.get(idx);
    }
}
```

---

##  7. How to Run

### Compile
```bash
cd src
javac *.java
```

### Generator 
```bash
# From project root
javac src/CodeGenerator.java
java -cp src CodeGenerator
```

### Run
```bash
java -cp src Main
```

### Example Output
```
Enter promotion code: prom
Eligible: true
```

---


