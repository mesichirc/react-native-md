#include <string.h>
//#include <bits/ctype_inlines.h>
#include "react-native-md.h"
#include<stdio.h>
#include<stdlib.h>


namespace md {
    void write_index(byte_code* bc, size_t id) {
        if (id <= MAX_BYTE) {
            bc_push(bc, index);
            bc_push(bc, id);
        } else {
            bc_push(bc, index4);
            bc_push(bc, (id >> 24) & 0xFF);
            bc_push(bc, (id >> 16) & 0xFF);
            bc_push(bc, (id >> 8) & 0xFF);
            bc_push(bc, id & 0xFF);
        }
    }
    void write_string(byte_code* bc, const char* chars, size_t size) {
        str s;
        s.len = size;
        s.buf = chars;
        size_t id = strings_push(&bc->strings, s);
        write_index(bc, id);
    }

    size_t strings_push(str_arr* ss, str s) {
        if (ss->size + 1 >= ss->capacity) {
            ss->capacity *= 2;
            strings_grow(ss);
        }
        ss->data[ss->size] = s;
        memcpy(ss->data + ss->size, &s, sizeof(str));
        return ss->size++;
    }

    void bc_push(byte_code* bc, uint8_t byte) {
        if (bc->len + 1 >= bc->capacity) {
            bc->capacity *= 2;
            bc_grow(bc);
        }
        bc->buf[bc->len] = byte;
        bc->len++;
    }

    void  strings_grow(str_arr* s) {
        s->data = (str*)realloc(s->data, s->capacity * sizeof(str));
    }

    void bc_grow(byte_code* bc) {
        bc->buf = (uint8_t*)realloc(bc->buf, bc->capacity * sizeof(uint8_t));
    }

    int md_enter_block(MD_BLOCKTYPE type, void * detail, void* userdata) {
        byte_code* bc = (byte_code*) userdata;
        switch (type) {
            case MD_BLOCK_H:
                bc_push(bc, h_start);
                bc_push(bc, h_start + ((MD_BLOCK_H_DETAIL *)detail)->level);
                break;
            case MD_BLOCK_CODE: {
                bc_push(bc,fence_start);
                MD_BLOCK_CODE_DETAIL* d = (MD_BLOCK_CODE_DETAIL *)detail;
                // CHAR
                bc_push(bc, d->fence_char);
                // LANG
                write_string(bc, d->lang.text, d->lang.size);
                // INFO
                write_string(bc, d->info.text, d->info.size);
            } break;
            case MD_BLOCK_UL: {
                bc_push(bc, ul_start);
                MD_BLOCK_UL_DETAIL* d = (MD_BLOCK_UL_DETAIL*) detail;
                bc_push(bc, d->mark);
            } break;
            case MD_BLOCK_OL: {
                bc_push(bc, ol_start);
                MD_BLOCK_OL_DETAIL* d = (MD_BLOCK_OL_DETAIL*) detail;
                bc_push(bc, d->mark_delimiter);
                write_index(bc, d->start);
            } break;
            case MD_BLOCK_LI: {
                bc_push(bc, li_start);
            } break;
            case MD_BLOCK_P:
                bc_push(bc, p_start);
                break;
            case MD_BLOCK_QUOTE:
                bc_push(bc, quote_start);
                break;
            default:
                break;
        }
        return 0;
    }

    int md_leave_block(MD_BLOCKTYPE type, void* detail, void* userdata) {
        byte_code* bc = (byte_code*) userdata;
        switch (type) {
            case MD_BLOCK_H:
                bc_push(bc, h_end);
                break;
            case MD_BLOCK_UL: {
                bc_push(bc, ul_end);
            } break;
            case MD_BLOCK_LI: {
                bc_push(bc, li_end);
            } break;
            case MD_BLOCK_OL: {
                bc_push(bc, ol_end);
            } break;
            case MD_BLOCK_CODE:
                bc_push(bc, fence_end);
                break;
            case MD_BLOCK_P:
                bc_push(bc, p_end);
                break;
            case MD_BLOCK_QUOTE:
                bc_push(bc, quote_end);
                break;
            default:
                break;
        }
        return 0;
    }



    int md_enter_span(MD_SPANTYPE type, void* detail, void* userdata) {
        byte_code* bc = (byte_code*) userdata;
        switch (type) {
            case MD_SPAN_EM:
                bc_push(bc, em_start);
                break;
            case MD_SPAN_STRONG:
                bc_push(bc, bold_start);
                break;
            case MD_SPAN_A: {
                MD_SPAN_A_DETAIL* a = (MD_SPAN_A_DETAIL*) detail;
                bc_push(bc, link_start);
                write_string(bc, a->href.text,  a->href.size);
                write_string(bc, a->title.text, a->title.size);
            } break;
            case MD_SPAN_IMG: {
                MD_SPAN_IMG_DETAIL* i = (MD_SPAN_IMG_DETAIL*) detail;
                bc_push(bc, img);
                write_string(bc, i->src.text,   i->src.size);
                write_string(bc, i->title.text, i->title.size);
                _state.image_entered = true;
            } break;
            default:
                break;
        }
        return 0;
    }

    int md_leave_span(MD_SPANTYPE type, void* detail, void* userdata) {
        byte_code* bc = (byte_code*) userdata;
        switch (type) {
            case MD_SPAN_EM:
                bc_push(bc, em_end);
                break;
            case MD_SPAN_STRONG:
                bc_push(bc, bold_end);
                break;
            case MD_SPAN_IMG: {
                _state.image_entered = false;
            } break;
            case MD_SPAN_A: {
                bc_push(bc, link_end);
            } break;
            default:
                break;
        }
        return 0;
    }

    int md_text(MD_TEXTTYPE type, const MD_CHAR* chars, MD_SIZE size, void* userdata) {
        byte_code* bc = (byte_code*) userdata;
        if (_state.image_entered) {
            bc_push(bc, img_alt);
            write_string(bc, chars, size);
        }  else {
            bc_push(bc, txt);
            write_string(bc, chars, size);
        }
        return 0;
    }

    void init_parser(MD_PARSER* p) {
        p->abi_version = 0;
        p->flags = MD_FLAG_NOHTML | MD_FLAG_PERMISSIVEAUTOLINKS;
        p->enter_block = md_enter_block;
        p->leave_block = md_leave_block;
        p->enter_span = md_enter_span;
        p->leave_span  = md_leave_span;
        p->text = md_text;
        p->syntax = NULL;
    }

    void strings_init(str_arr* strings) {
        strings->capacity = 8;
        strings->data = (str*)malloc(8 * sizeof(str));
        strings->size = 0;
    }

    void bc_init(byte_code* bc, const char* id) {
        bc->capacity = INITAL_CAP;
        bc->buf = (uint8_t*)malloc(INITAL_CAP * sizeof(uint8_t));
        bc->len = 0;
        bc->id = id;
        bc->strings.capacity = 8;
        bc->strings.size = 0;
        bc->strings.data = (str*)malloc(INITAL_CAP * sizeof(str));
    }

    void int_arr_push(int_arr* arr, uint32_t i) {
        if (arr->size + 1 >= arr->capacity) {
            arr->ptr = (uint32_t *)realloc((void*)arr->ptr, arr->capacity * 2 * sizeof(uint32_t));
            arr->capacity *= 2;
        }
        arr->ptr[arr->size] = i;
        arr->size++;
    }
    void int_arr_init(int_arr* arr) {
        arr->size = 0;
        arr->capacity = 2;
        arr->ptr = (uint32_t*)malloc(2 * sizeof(uint32_t));
    }

    void parse(const char* id, const char *source, uint32_t len, void *userdata,
               void (*cb)(void *ud, byte_code bc)) {
        static MD_PARSER parser;
        init_parser(&parser);
        byte_code bc;
        bc_init(&bc, id);
        md_parse(source, len, &parser, &bc);
        {
            cb(userdata, bc);
        }
//        free(bc.strings.data);
//        bc.strings.data = NULL;
    }
}
