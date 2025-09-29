#include "ios"
#ifdef __cplusplus
#import "react-native-md.h"
#endif
#import "Md.h"
#import "Range.h"
#import <React/RCTConvert.h>


void callback(void * ud, md::byte_code byte_code) {
    NSString *idMSg = [NSString stringWithUTF8String:byte_code.id];
    NSMutableArray *array = [NSMutableArray array]; // Создаем пустой NSMutableArray
    for (size_t i = 0; i < byte_code.len; i++) {
        [array addObject:[NSNumber numberWithUnsignedChar:byte_code.buf[i]]]; // Добавляем каждый элемент в массив
    }

    NSArray *resultArray = [NSArray arrayWithArray:array];

    NSMutableArray *arrayStr = [NSMutableArray array]; // Создаем пустой NSMutableArray
    for (size_t i = 0; i < byte_code.strings.size; i++) {
        
        const char *a = byte_code.strings.data[i].buf;
        long b = byte_code.strings.data[i].len;
        NSString *stringData = [[NSString alloc] initWithBytes: byte_code.strings.data[i].buf length: byte_code.strings.data[i].len encoding: NSUTF8StringEncoding];
        if (a != nil) {
            if (stringData != nil) {
                [arrayStr addObject:stringData];
            } else {
                [arrayStr addObject:@""];
            }
            
        }  else {
            [arrayStr addObject:@""];
        }
       
    }
    [Md addMsg: idMSg strings:arrayStr buffArray: resultArray];
}


@implementation Md
static CGFloat avaSize = 50.0;
static NSMutableDictionary *msgs = [[NSMutableDictionary alloc] init];
static NSMutableDictionary *MDTheme = [[NSMutableDictionary alloc] init];
static NSMutableString *token = [NSMutableString stringWithString:@""];

+ (NSMutableDictionary *)getMsgs {
    return msgs;
}

+ (NSString *)getToken {
    NSString *tokenCopy = [token copy];
    return tokenCopy;
}

+ (CGFloat)getAvaSize {
    return avaSize;
}
+ (NSDictionary *)getTheme {
    return MDTheme;
}

+(void)addMsg: (NSString *)idMsg strings:(NSArray *)strings buffArray: (NSArray *)buffArray  {
    NSMutableDictionary *anotherDictionary = [NSMutableDictionary dictionary];
    [anotherDictionary setObject: strings forKey: @"strings"];
    [anotherDictionary setObject: buffArray forKey: @"buffArray"];
    [msgs setObject: anotherDictionary forKey: idMsg];

}


RCT_EXPORT_MODULE()
// Example method
// See // https://reactnative.dev/docs/native-modules-ios
RCT_EXPORT_METHOD(setToken: (NSString *)data)
{
    [token setString:data];
}

RCT_EXPORT_METHOD(free: (NSString *)data)
{
    [msgs removeObjectForKey:data];
}
RCT_EXPORT_METHOD(setTheme: (NSDictionary *)data resolve:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject)
{
  @try {
      NSNumber *h1 = data[@"h1"];
      NSNumber *h2 = data[@"h2"];
      NSNumber *h3 = data[@"h3"];
      NSNumber *h4 = data[@"h4"];
      NSNumber *h5 = data[@"h5"];
      NSNumber *h6 = data[@"h6"];
      NSNumber *textSize = data[@"textSize"];
      NSString *textTypeface = data[@"textTypeface"];
      NSNumber *textColor = data[@"textColor"];
      NSNumber *codeBgColor = data[@"textColor"];
      NSNumber *codeColor = data[@"codeColor"];
      NSNumber *codePadding = data[@"codePadding"];
      NSNumber *blockMargin = data[@"blockMargin"];
      NSNumber *avatarRightPadding = data[@"avatarRightPadding"];
      NSNumber *itemSeparatorHeight = data[@"itemSeparatorHeight"];
      NSNumber *linkColor = data[@"linkColor"];
      UIColor *uiLinkColor = [RCTConvert UIColor:linkColor];
      UIColor *uiTextColor = [RCTConvert UIColor:textColor];
      UIColor *uiСodeBgColor = [RCTConvert UIColor:codeBgColor];
      UIColor *uiCodeColor = [RCTConvert UIColor:codeColor];


      NSDictionary *theme = @{
          @"h1": h1,
          @"h2": h2,
          @"h3": h3,
          @"h4": h4,
          @"h5": h5,
          @"h6": h6,
          @"textSize": textSize,
          @"codePadding": codePadding,
          @"codeBgColor": uiСodeBgColor,
          @"codeColor": uiCodeColor,
          @"blockMargin": blockMargin,
          @"itemSeparatorHeight": itemSeparatorHeight,
          @"linkColor": uiLinkColor,
          @"textColor": uiTextColor,
          @"textTypeface": uiTextColor,
          @"avatarRightPadding": avatarRightPadding,

      };

      [MDTheme setDictionary: theme];

      resolve(@"123");
  }
  @catch(NSException *exception){
      NSError *error = [NSError errorWithDomain:@"YourDomain" code:999 userInfo:@{}];

      reject(@"400", @"qweq", error);
  }
}

- (void)parseMd: (NSMutableDictionary *)userData byteCode:(md::byte_code)byteCode  {
    NSLog(@"Выполняется функция myFunction");
    // Добавьте действия, которые должны выполняться в этой функции
}

- (NSArray *)generateDataForView:(NSArray *)buffArray strings:(NSArray *)strings widthTextBlock:(NSNumber *)widthTextBlock  {
    NSMutableArray *arrayAttr = [NSMutableArray array];
    NSMutableArray *lableAttr = [NSMutableArray array];
    NSMutableArray *rangeArray = [NSMutableArray array];
    NSMutableArray *labelsArray = [NSMutableArray array];
    NSMutableArray *stringsArray = [NSMutableArray array];
    NSMutableString *fullString = [NSMutableString stringWithString:@""];
    NSMutableString *fullStringRes = [NSMutableString stringWithString:@""];
    NSNumber *heightHeader = @0;
    double fullHeight = 0;
    NSDictionary *theme = [Md getTheme];
    NSNumber *sizeFont = [theme objectForKey: @"textSize"];
    UIColor *textColor = [theme objectForKey: @"textColor"];
    NSString *textTypeface = @"Helvetica";
    UIFont *font = [UIFont fontWithName:textTypeface size:[sizeFont floatValue]];
    
    NSDictionary *attributes = @{ NSFontAttributeName: font,
                                  NSForegroundColorAttributeName: textColor
                                };
    
    
    bool isNeedToCalcHeader = false;
    int liPosition = 0;
    NSString *liType;
    for (int i = 0; i < buffArray.count; i++) {
        NSNumber *number = buffArray[i];
        if ([number isEqual:@18]) {
            NSArray *res = [self calcIndex: buffArray prevIndex:i];
            int indexStrings = [res[1] intValue];
            NSString *url = strings[indexStrings];
            int nextI = [res[0] intValue];
            NSArray *resTitle = [self calcIndex: buffArray prevIndex:nextI];
            int indexTitle = [resTitle[1] intValue];
            NSString *t = strings[indexTitle];
            int nextIAfterTitle = [resTitle[0] intValue];
            NSUInteger l = fullString.length;

            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            NSDictionary *theme = MDTheme;
            UIColor *linkColor = [theme objectForKey:@"linkColor"];
            NSDictionary *attributes = @{
                                          NSForegroundColorAttributeName: linkColor,
                                          NSLinkAttributeName: url,
                                        };

            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
            i = nextIAfterTitle;
        }

        // header
        if ([number isEqual:@0]) {
            UILabel *label = [[UILabel alloc] init];
            [stringsArray addObject:@""];
            [labelsArray addObject:label];
            
            isNeedToCalcHeader = true;
            NSNumber *typeHeader = buffArray[i + 1];
            i = i + 1;
            NSDictionary *attributes = [self generateAttrHeaders: typeHeader];
            heightHeader = @0;
            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        // fence_start
        if ([number isEqual:@15]) {
            if (fullString.length > 0) {
                [fullString appendString:@"\n"];
            }
            UILabel *label = [[UILabel alloc] init];
            [labelsArray addObject:label];
            [stringsArray addObject:@""];
            NSDictionary *theme = MDTheme;
            i = i + 5; // пропускаем следующие 5 байт, потому что там лежит какая-то мета информация о коде
            NSMutableParagraphStyle *paragraphStyle = [[NSMutableParagraphStyle alloc] init];
            paragraphStyle.headIndent = 20;
            UIColor *linkColor = [theme objectForKey:@"linkColor"];

            NSDictionary *attributes = @{
                                        };


            NSDictionary *attributesLable = @{
                @"backgroundColor": [UIColor blueColor]
                                        };

            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
            [lableAttr addObject:attributesLable];
        }

        // p_start
        if ([number isEqual:@19]) {
            UILabel *label = [[UILabel alloc] init];
            [stringsArray addObject:@""];
            [labelsArray addObject:label];

            NSDictionary *attributes = @{
                                        };

            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }

        // img
        if ([number isEqual:@17]) {
            NSArray *res = [self calcIndex: buffArray prevIndex:i];
            int indexStrings = [res[1] intValue];
            int nextI = [res[0] intValue];
            NSString *url = strings[indexStrings];
            i = nextI;
            UILabel *label = [labelsArray lastObject];
            CGFloat h = [Md calcHeightText:fullString width:[widthTextBlock doubleValue] fontSize:[sizeFont floatValue]];
            fullHeight = fullHeight + h;
            NSMutableAttributedString *string = [[NSMutableAttributedString alloc] initWithString:fullString attributes: attributes];
            
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSDictionary *arr = arrayAttr[i];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                NSNumber *startRange = [item objectForKey:@"startRange"];
                long len = [endRange intValue] - [startRange intValue];
                [string addAttributes:arr range:NSMakeRange([startRange intValue], len)];
            }
            label.numberOfLines = 0;
            label.lineBreakMode = NSLineBreakByWordWrapping;
            label.textAlignment = NSTextAlignmentLeft;
            rangeArray = [NSMutableArray array];
            arrayAttr = [NSMutableArray array];
            [fullString setString:@""];
            
            NSTextAttachment *textAttachment = [[NSTextAttachment alloc] init];
            NSURL *nsUrl = [NSURL URLWithString: url];
            NSData *imageData = [NSData dataWithContentsOfURL:nsUrl];
            UIImage *image = [UIImage imageWithData:imageData];
            double wImg = [widthTextBlock doubleValue] / 2;
            double hImg = [widthTextBlock doubleValue] / 2;
            textAttachment.image = image;
            textAttachment.bounds = CGRectMake(0, 0, wImg, hImg);
            NSAttributedString *imageString = [NSAttributedString attributedStringWithAttachment:textAttachment];
            NSMutableAttributedString *mergedString = [[NSMutableAttributedString alloc] initWithAttributedString:string];
            [mergedString appendAttributedString:imageString];

            label.frame = CGRectMake(0, 0, [widthTextBlock doubleValue], h + hImg);
            label.attributedText = mergedString;
            [labelsArray replaceObjectAtIndex:labelsArray.count - 1 withObject:label];
            
            fullHeight = fullHeight + hImg;
            
            UILabel *labelMore = [[UILabel alloc] init];
            [labelsArray addObject:labelMore];;
        }
        // quote_start
        if ([number isEqual:@23]) {

            NSMutableParagraphStyle *paragraphStyle = [[NSMutableParagraphStyle alloc] init];
            paragraphStyle.firstLineHeadIndent = 10.0;

            NSDictionary *attributes = @{
                NSParagraphStyleAttributeName:paragraphStyle,
            };
            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        // ul_start
        if ([number isEqual:@25]) {
            NSDictionary *attributes = @{};
            liType = @"ul";
            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        // OL_START
        if ([number isEqual:@27]) {
            NSDictionary *attributes = @{};
            liPosition = 0;
            liType = @"ol";
            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        //ul_Start
        if ([number isEqual:@29]) {
            NSDictionary *attributes = @{};
            if ([liType isEqual:@"ol"]) {
                liPosition = liPosition + 1;
                NSString *greeting = [NSString stringWithFormat:@"%d. ", liPosition];
                [fullString appendString:greeting];
            }

            if ([liType isEqual:@"ul"]) {
                NSString *greeting = @"- ";
                [fullString appendString:greeting];
            }

            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];
            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        //BOLD
        if ([number isEqual:@13]) {
            NSNumber *textSize = [MDTheme objectForKey:@"textSize"];
            UIFont *boldFont = [UIFont boldSystemFontOfSize:[textSize floatValue]];
            NSDictionary *attributes = @{
                                          NSFontAttributeName: boldFont
                                        };

            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];

            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        //Italic
        if ([number isEqual:@11]) {
            NSNumber *textSize = [MDTheme objectForKey:@"textSize"];
            UIFont *italicFont = [UIFont italicSystemFontOfSize:[textSize floatValue]];
            NSDictionary *attributes = @{
                                          NSFontAttributeName: italicFont
                                        };

            NSUInteger l = fullString.length;
            NSMutableDictionary *range = [self createRange:@(l) rangeEnd:0 type:number];

            [arrayAttr addObject:attributes];
            [rangeArray addObject:range];
        }
        //Text
        if ([number isEqual:@8]) {
            NSArray *res = [self calcIndex: buffArray prevIndex:i];
            int indexStrings = [res[1] intValue];
            int nextI = [res[0] intValue];
            NSString *t = strings[indexStrings];

            if (isNeedToCalcHeader) {
                NSDictionary *attrHeadr = [arrayAttr lastObject];
                UIFont *fontForHeader = attrHeadr[@"NSFont"];
                NSNumber *h =  @([Md calcHeightText:t width:[widthTextBlock doubleValue]  fontSize:fontForHeader.pointSize]);
                heightHeader = @([h floatValue]);
                isNeedToCalcHeader = false;

            }
            [fullString appendString:t];
            [fullStringRes appendString:t];
            i = nextI;
        }
        //Ol_end
        if ([number isEqual:@30]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@29] && [endRange isEqualToNumber:@0]) {
                    [fullString appendString:@"\n"];
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }

        //quote_end
        if ([number isEqual:@24]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@23] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }

        //p_end
        if ([number isEqual:@20]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@19] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
            
            UILabel *label = [labelsArray lastObject];
            CGFloat h = [Md calcHeightText:fullString width:[widthTextBlock doubleValue] fontSize:[sizeFont floatValue]];
            label.frame = CGRectMake(0, 0, [widthTextBlock doubleValue], h);
            fullHeight = fullHeight + h;
            NSMutableAttributedString *string = [[NSMutableAttributedString alloc] initWithString:fullString attributes: attributes];
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSDictionary *arr = arrayAttr[i];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                NSNumber *startRange = [item objectForKey:@"startRange"];
                long len = [endRange intValue] - [startRange intValue];
                [string addAttributes:arr range:NSMakeRange([startRange intValue], len)];
            }
            label.numberOfLines = 0;
            label.lineBreakMode = NSLineBreakByWordWrapping;
            label.textAlignment = NSTextAlignmentLeft;
            label.attributedText = string;
            rangeArray = [NSMutableArray array];
            arrayAttr = [NSMutableArray array];
            [fullString setString:@""];
            [labelsArray replaceObjectAtIndex:labelsArray.count - 1 withObject:label];
        }
        //ul_end
        if ([number isEqual:@26]) {
            liPosition = 0;
            liType = nil;
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@25] && [endRange isEqualToNumber:@0]) {
                    [fullString appendString:@"\n"];
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //ol_end
        if ([number isEqual:@28]) {
            liPosition = 0;
            liType = nil;
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@27] && [endRange isEqualToNumber:@0]) {
                    [fullString appendString:@"\n"];
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //Bold_end
        if ([number isEqual:@14]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@13] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //Italic_end
        if ([number isEqual:@12]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@11] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //fence_end
        if ([number isEqual:@16]) {
            UILabel *label = [labelsArray lastObject];
            UIColor *codeBGColor = [theme objectForKey: @"codeBgColor"];
            UIColor *codeColor = [theme objectForKey: @"codeColor"];
            NSNumber *codePadding = [theme objectForKey: @"codePadding"];
            
            label.text = fullString;
            label.backgroundColor = codeBGColor;
            NSString *trimmedString = @"";
            
            if (fullString.length != 0) {
                trimmedString =  [fullString substringToIndex:[fullString length] - 1];
            } else {
                trimmedString = strings[0];
            }
            
            
            CGFloat h = [Md calcHeightText:trimmedString width:[widthTextBlock doubleValue] fontSize:[sizeFont floatValue]];
            fullHeight = fullHeight + h + [codePadding intValue];
            label.frame = CGRectMake(0, 0, [widthTextBlock doubleValue], h + [codePadding intValue]);
            label.numberOfLines = 0;
            label.lineBreakMode = NSLineBreakByWordWrapping;
            label.textAlignment = NSTextAlignmentLeft;
            // Устанавливаем радиус скругления углов
            label.layer.cornerRadius = [codePadding intValue]; // Здесь можно указать любое значение радиуса

            // Включаем обрезание по границам скругленных углов
            label.layer.masksToBounds = YES;

            NSMutableParagraphStyle *paragraphStyle = [[NSMutableParagraphStyle alloc] init];
            paragraphStyle.headIndent = [codePadding intValue];
            paragraphStyle.firstLineHeadIndent = [codePadding intValue];
            paragraphStyle.tailIndent = -[codePadding intValue];
            NSDictionary *attributesCodeBlock = @{ NSFontAttributeName: font,
                                          NSForegroundColorAttributeName: codeColor,
                                                   NSParagraphStyleAttributeName: paragraphStyle
                                        };

            NSMutableAttributedString *string = [[NSMutableAttributedString alloc] initWithString:trimmedString attributes: attributesCodeBlock];
     
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSDictionary *arr = arrayAttr[i];

                NSNumber *endRange = [item objectForKey:@"endRange"];
                NSNumber *startRange = [item objectForKey:@"startRange"];
                long len = [endRange intValue] - [startRange intValue];
                [string addAttributes:arr range:NSMakeRange([startRange intValue], len)];
            }
            
            rangeArray = [NSMutableArray array];
            arrayAttr = [NSMutableArray array];
            [fullString setString:@""];
            label.attributedText = string;
            [labelsArray replaceObjectAtIndex:labelsArray.count - 1 withObject:label];
            
            
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@15] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //Link_end
        if ([number isEqual:@31]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@18] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];
                }
            }
        }
        //Header_end
        if ([number isEqual:@7]) {
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSNumber *type = [item objectForKey:@"type"];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                if ([type isEqualToNumber:@0] && [endRange isEqualToNumber:@0]) {
                    [item setObject:@(fullString.length) forKey:@"endRange"];

                }
            }
            
            UILabel *label = [labelsArray lastObject];
            label.text = fullString;
            CGFloat h = [heightHeader floatValue];
            label.frame = CGRectMake(0, 0, [widthTextBlock doubleValue], h);
            fullHeight = fullHeight + h;
            NSMutableAttributedString *string = [[NSMutableAttributedString alloc] initWithString:fullString attributes: attributes];
            
            for (int i = 0; i < rangeArray.count; i++) {
                NSMutableDictionary *item = rangeArray[i];
                NSDictionary *arr = arrayAttr[i];
                NSNumber *endRange = [item objectForKey:@"endRange"];
                NSNumber *startRange = [item objectForKey:@"startRange"];
                long len = [endRange intValue] - [startRange intValue];
                [string addAttributes:arr range:NSMakeRange([startRange intValue], len)];
            }
            label.numberOfLines = 0;
            label.lineBreakMode = NSLineBreakByWordWrapping;
            label.textAlignment = NSTextAlignmentLeft;
            label.attributedText = string;
            rangeArray = [NSMutableArray array];
            arrayAttr = [NSMutableArray array];
            [fullString setString:@""];
            
            [labelsArray replaceObjectAtIndex:labelsArray.count - 1 withObject:label];
        }
    }

    return @[arrayAttr, rangeArray, fullStringRes, heightHeader, labelsArray, @(fullHeight)];
}
- (NSMutableDictionary *)createRange: (NSNumber *)rangeStart rangeEnd:(NSNumber *)rangeEnd type:(NSNumber *)type {
    NSMutableDictionary *range = [[NSMutableDictionary alloc] init];
    [range setObject: rangeStart forKey: @"startRange"];
    if (rangeEnd != nil) {
        [range setObject: rangeEnd forKey: @"endRange"];
    } else {
        [range setObject: @(0) forKey: @"endRange"];
    }

    [range setObject: type forKey: @"type"];

    return range;
}

- (NSDictionary *)generateAttrHeaders: (NSNumber *)type {
    NSDictionary *attributes = @{};
    NSDictionary *theme = MDTheme;
    if ([type isEqual:@1]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h1"];
        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:32.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }

    }
    if ([type isEqual:@2]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h2"];

        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:30.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }
    }
    if ([type isEqual:@3]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h3"];
        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:28.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }
    }
    if ([type isEqual:@4]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h4"];
        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:26.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }
    }
    if ([type isEqual:@5]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h5"];
        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:24.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }
    }
    if ([type isEqual:@6]) {
        NSNumber *sizeNumber = [theme objectForKey:@"h6"];
        if (sizeNumber != nil) {
            UIFont *font = [UIFont boldSystemFontOfSize:[sizeNumber floatValue]];
            attributes = @{
               NSFontAttributeName:font
             };
        } else {
            UIFont *font = [UIFont boldSystemFontOfSize:22.0];
            attributes = @{
               NSFontAttributeName:font
             };
        }
    }

    return attributes;
}

- (NSArray *)calcIndex: (NSArray *)array prevIndex:(int)index {

    int newIndex = 0;
    int indexToStringsArray = 0;
    int nextIndex = index;

    if ([array[nextIndex + 1] isEqual:@9]) {
        newIndex = nextIndex + 2;
        indexToStringsArray = [array[nextIndex + 2] intValue];
    }

//    if ([array[nextIndex + 1] isEqual:@10]) {
//        newIndex = nextIndex + 5;
//        indexToStringsArray = [array[nextIndex + 2] intValue];
//
//        for (int i = index + 1; i <= nextIndex;i++) {
//
//
//        }
//    }
//
    return @[@(newIndex), @(indexToStringsArray)];
}

RCT_EXPORT_METHOD(batchParseAndMeasure: (NSArray*)data width:(double)width resolve:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject)
{
    CGFloat height;
    CGFloat heightTitle;
    NSMutableDictionary *heightMap = [NSMutableDictionary dictionary];

    for (NSDictionary *object in data) {
        NSString *avatar = @"";
        NSString *title = @"";
        NSString *idMsg = object[@"id"];
        BOOL isThreadScreen = object[@"isThreadScreen"];
        NSNumber *booleanIsThreadScreenNumber = [NSNumber numberWithBool:isThreadScreen];

        NSString *type = object[@"type"];
        NSNumber *replyCount = nil;
        if ([object objectForKey:@"avatar"] != nil) {
            avatar = object[@"avatar"];
        }

        if ([object objectForKey:@"replyCount"] != nil) {
            replyCount = object[@"replyCount"];
        }


        if ([object objectForKey:@"title"] != nil) {
            title = object[@"title"];
        }
        NSString *msg = object[@"src"];

        const char *charId = [idMsg UTF8String];
        const char *charMsg = [msg UTF8String];
        NSUInteger length = [msg lengthOfBytesUsingEncoding:NSUTF8StringEncoding] ;
        uint32_t lengthAsUint32 = (uint32_t)length;


        heightTitle = [Md calcHeightText:title width:width - avaSize fontSize:20.0];
        NSNumber *numberTitle = [NSNumber numberWithFloat: heightTitle ];

        md::parse(charId, charMsg,lengthAsUint32, (__bridge void *)msgs, callback);

        NSMutableDictionary *data = [Md getMsgs];
        if ([data objectForKey:idMsg]) {
            NSMutableDictionary *value = [data objectForKey:idMsg];
            NSArray *strings = [value objectForKey:@"strings"];
            NSArray *buffArray = [value objectForKey:@"buffArray"];

            NSArray *result = [self generateDataForView:buffArray strings:strings widthTextBlock:@(width - avaSize - 10)];
            NSArray *rangeArray = result[1];
            NSArray *arrayAttr = result[0];
            NSString *strResult = result[2];
            NSNumber *diffHeader = result[3];
            NSNumber *labelsArray = result[4];
            NSNumber *fullHeight = result[5];

            NSMutableDictionary *dataObject = [msgs objectForKey:idMsg];

            [dataObject setObject: numberTitle forKey: @"heightTitle"];
            [dataObject setObject: msg forKey: @"text"];
            [dataObject setObject: avatar forKey: @"avatar"];
            [dataObject setObject: booleanIsThreadScreenNumber forKey: @"isThreadScreen"];
            [dataObject setObject: title forKey: @"title"];
            [dataObject setObject: rangeArray forKey: @"rangeArray"];
            [dataObject setObject: arrayAttr forKey: @"arrayAttr"];
            [dataObject setObject: strResult forKey: @"fullString"];
            [dataObject setObject: labelsArray forKey: @"labelsArray"];
            [dataObject setObject: type forKey: @"type"];
            if (replyCount != nil) {
                [dataObject setObject: replyCount forKey: @"replyCount"];
            }



            NSNumber *textSize = [MDTheme objectForKey:@"textSize"];
            NSNumber *avatarRightPadding = [MDTheme objectForKey:@"avatarRightPadding"];
            height = [Md calcHeightText:strResult width:width - avaSize - [avatarRightPadding intValue] fontSize:[textSize floatValue]];

            NSNumber *numberMsgHeight = [NSNumber numberWithFloat: height ];
            NSInteger intMsgHeight = [numberMsgHeight floatValue];
            NSInteger intdiffHeader = [diffHeader floatValue];
            [dataObject setObject: @(intMsgHeight + intdiffHeader) forKey: @"height"];
                NSInteger intTitleHeight = [numberTitle floatValue];


            NSInteger sum = [fullHeight floatValue] + intTitleHeight + [diffHeader floatValue];
            NSNumber *heightMsgAndTitle = [NSNumber numberWithInteger:sum];

            if ([heightMsgAndTitle intValue] < 50 && ![type  isEqual: @"SYSTEM_MSG_TYPE"]) {
                heightMsgAndTitle = @50;
            }
            
            if (replyCount != nil) {
                heightMsgAndTitle = [NSNumber numberWithInteger:[heightMsgAndTitle doubleValue] + 16];
            }
            [heightMap setObject:heightMsgAndTitle forKey:idMsg];
        }

    }
    resolve(heightMap);
}

// Don't compile this code when we build for the old architecture.
#ifdef RCT_NEW_ARCH_ENABLED
- (std::shared_ptr<facebook::react::TurboModule>)getTurboModule:
    (const facebook::react::ObjCTurboModule::InitParams &)params
{
    return std::make_shared<facebook::react::NativeMdSpecJSI>(params);
}
#endif

+ (CGFloat)calcHeightText:(NSString *)text width:(double)width fontSize:(float)fontSize {
    UIFont *font = [UIFont systemFontOfSize:fontSize]; // Укажите нужный шрифт

    // Определение прямоугольника, в котором будет размещен текст
    CGSize maxSize = CGSizeMake(width, CGFLOAT_MAX); // Ширина фрейма и максимальная высота
    CGRect textRect = [text boundingRectWithSize:maxSize options:NSStringDrawingUsesLineFragmentOrigin attributes:@{NSFontAttributeName: font} context:nil];

    CGFloat height = ceil(textRect.size.height);

    return height;// Здесь получаем округленную высоту
}

@end
