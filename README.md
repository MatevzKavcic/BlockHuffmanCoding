# BlockHuffmanCoding

# Methods Overview

## 1. `getBlockFrequencies(String filePath, int blockSize)`


### Parameters

| Parameter | Type | Description |
|---|---|---|
| `filePath` | `String` | Path to the `.mkv` file |
| `blockSize` | `int` | Size of the bit block (8 or 16) |

### Returns

```java
Map<String, Integer>
```

A hashmap where:
- key = binary block
- value = frequency of occurrence


## 2. `printMap(Map<String, Integer> map, int limit, String title)`

### Purpose
Prints the contents of a frequency hashmap.... visuals for beter representation.... nothing else

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `map` | `Map<String, Integer>` | Frequency hashmap |
| `limit` | `int` | Maximum entries to print |
| `title` | `String` | Section title |

### Example

```java
printMap(blocks16, 10, "16-bit Blocks");
```


## 3. `calculateProbabilities(Map<String, Integer> frequencies)`

### Purpose
Calculates probabilities for each bit block using the frequency map.    

### Formula

Probability is calculated as:

\[
P(x) = \frac{\text{frequency of }x}{\text{total number of blocks}}
\]

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `frequencies` | `Map<String, Integer>` | Frequency hashmap |

### Returns

```java
Map<String, Double>
```

A hashmap where:
- key = binary block
- value = probability

## 4. `printProbabilityMap(Map<String, Double> map, int limit, String title)`

### Purpose
Prints probabilities for bit blocks.  Again only for the visual effect

### Parameters

| Parameter | Type | Description |
|---|---|---|
| `map` | `Map<String, Double>` | Probability hashmap |
| `limit` | `int` | Maximum entries to print |
| `title` | `String` | Section title |

