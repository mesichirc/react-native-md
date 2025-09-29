//
//  SNTextView.h
//  SNTextView
//
//  Created by mo on 9/25/17.
//  Copyright © 2017 standardnotes. All rights reserved.
//

#import <Foundation/Foundation.h>
#import <UIKit/UIKit.h>
#import <React/RCTShadowView.h>

@interface RCTMarkdownView : UIView
@property (nonatomic, strong) NSString *msgId;
@property (nonatomic, strong) NSNumber *isThreadScreen;
@property (nonatomic, strong) NSNumber *avaSize;
@property (nonatomic, copy) RCTBubblingEventBlock onHandlePress;
@property (nonatomic, copy) RCTBubblingEventBlock onHandleUrl;

- (void)drawAva:(NSString *)url;

@end
