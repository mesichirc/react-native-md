#ifdef __cplusplus
#import "react-native-md.h"
#endif

#ifdef RCT_NEW_ARCH_ENABLED
#import "RNMdSpec.h"

@interface Md : NSObject <NativeMdSpec>

#else
#import <React/RCTBridgeModule.h>


@interface Md : NSObject <RCTBridgeModule>
#endif
+ (CGFloat)calcHeightText:(NSString *)text width:(double)width fontSize:(float)fontSize;
- (NSArray *)generateDataForView:(NSArray *)buffArray strings:(NSArray *)strings widthTextBlock:(NSNumber *)widthTextBlock;
- (NSArray *)calcIndex: (NSArray *)array prevIndex:(int)index;
+ (NSMutableDictionary *)getMsgs;
+ (NSDictionary *)getTheme;
+ (void)addMsg: (NSString *)idMsg strings:(NSArray *)strings buffArray:(NSArray *)buffArray;
+ (NSString *)getToken;
+ (CGFloat)getAvaSize;
@end
