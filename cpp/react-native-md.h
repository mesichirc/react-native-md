#ifndef MD_H
#define MD_H
#include "md4c.h"
#include <cstdint>
#include <cstddef>


//#include <malloc.h>

namespace md {
typedef enum {
    h_start = 0,
    h1,
    h2,
    h3,
    h4,
    h5,
    h6,
    h_end,
    txt,
    index,
    index4,
    em_start,
    em_end,
    bold_start,
    bold_end,
    fence_start,
    fence_end,
    img,
    link_start,
    p_start,
    p_end,
    img_alt,
    // TODO: remove
    link_txt,
    quote_start,
    quote_end,
    ul_start,
    ul_end,
    ol_start,
    ol_end,
    li_start,
    li_end,
    link_end
} codepoint;

int md_enter_block(MD_BLOCKTYPE type, void * detail, void* userdata);
int md_leave_block(MD_BLOCKTYPE type, void* detail, void* userdata);
int md_enter_span(MD_SPANTYPE type, void* detail, void* userdata);
int md_leave_span(MD_SPANTYPE type, void* detail, void* userdata);
int md_text(MD_TEXTTYPE type, const MD_CHAR* str, MD_SIZE size, void* userdata);

typedef struct {
  size_t  len;
  const char* buf;
} str;
typedef struct {
    size_t  len;
    char* buf;
} str_buffer;
typedef struct {
    size_t size;
    uint32_t* ptr;
    size_t capacity;
} int_arr;

void int_arr_push(int_arr* arr, uint32_t i);
void int_arr_init(int_arr* arr);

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
typedef struct {
    bool image_entered;
} parser_state;
static parser_state _state;

void bc_grow(byte_code* bc);
void strings_grow(str_arr* s);
size_t strings_push(str_arr* ss, str s);
void bc_push(byte_code* bc, uint8_t byte);
#define INITAL_CAP 64
#define MAX_BYTE 255
void strings_init(str_arr* strings);
void bc_init(byte_code* bc, const char* id);

void parse(const char* id, const char *source, uint32_t len, void *userdata,
              void (*cb)(void *ud, byte_code bc));
void init_parser(MD_PARSER parser);
} // namespace md

#endif /* MD_H */
