#include <stddef.h>
#include <stdint.h>

typedef struct {
  size_t  len;
  const char* buf;
} str;
typedef struct {
  str    *data;
  size_t size;
  size_t capacity;
} str_arr;

typedef struct {
  size_t  len;
  size_t  capacity;
  uint8_t *buf;
  str_arr strings;
  const char* id;
} byte_code;


