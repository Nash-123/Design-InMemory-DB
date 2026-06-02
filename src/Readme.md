# In-Memory Database System

Implement a simplified in-memory database system.

The system stores records identified by a unique string `key`.

Each record contains multiple fields represented as:

```text
field -> integer value
```

The same object instance will be reused across all operations.

---

# Level 1

Implement the following operations.

---

## setOrInc

```java
String setOrInc(String key, String field, int value)
```

If:

* the key does not exist, create it
* the field does not exist, create it with the given value
* otherwise increment the existing value by `value`

Return:

* the updated value as a string

---

## get

```java
String get(String key, String field)
```

Return:

* the value associated with the field
* empty string if key or field does not exist

---

## delete

```java
boolean delete(String key, String field)
```

Delete the field from the record.

If the record has no remaining fields:

* remove the entire key from the database

Return:

* true if deletion occurred
* false otherwise

---

# Level 2

Implement:

```java
List<String> fetch(String field, int value)
```

Return all matching records where:

```text
record[field] == value
```

Output format:

```text
key(field=value)
```

Sort results alphabetically by key.

---

# Level 3

Implement TTL support.

---

## setOrIncWithTtl

```java
String setOrIncWithTtl(
    String key,
    String field,
    int value,
    long currentTime,
    long ttl
)
```

Expiry time:

```text
expiry = currentTime + ttl
```

Expired fields behave as deleted.

---

## get with time

```java
String get(String key, String field, long currentTime)
```

If expired:

* return empty string

---

# Level 4

Implement backup and restore.

---

## backup

```java
int backup()
```

Capture the complete database state.

Return:

* incremental backup id

---

## restore

```java
void restore(int backupId)
```

Restore database to exact snapshot state.

---

# Constraints

```text
1 <= operations <= 100000
```

Your implementation should avoid unnecessary time complexity.
