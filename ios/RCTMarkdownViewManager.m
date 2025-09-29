//
//  SNTextViewManager.m
//  SNTextView
//
//  Created by mo on 9/25/17.
//  Copyright © 2017 standardnotes. All rights reserved.
//

#import "RCTMarkdownViewManager.h"
#import "RCTMarkdownView.h"
#import <React/RCTFont.h>

@implementation RCTMarkdownViewManager {
    RCTMarkdownView *view;
}

RCT_EXPORT_MODULE()

- (UIView *)view
{   view = [[RCTMarkdownView alloc] init];
    return view;
}

RCT_EXPORT_VIEW_PROPERTY(id, NSString)
RCT_EXPORT_VIEW_PROPERTY(isThreadScreen, BOOL)
RCT_EXPORT_VIEW_PROPERTY(onHandlePress, RCTBubblingEventBlock)
RCT_EXPORT_VIEW_PROPERTY(onPressUrl, RCTBubblingEventBlock)

@end


