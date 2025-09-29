//
//  SNTextView.m
//  SNTextView
//
//  Created by mo on 9/25/17.
//  Copyright © 2017 standardnotes. All rights reserved.
//
#import "Md.h"
#import "RCTMarkdownView.h"

@implementation RCTMarkdownView

- (void)setId:(NSString *)msgId {
    _msgId = msgId;
    [self setNeedsDisplay];
    [self removeAllSubviews];
    [self draw];
    
 
}
- (void)setIsThreadScreen:(BOOL)isThreadScreen {
    NSNumber *booleanIsThreadScreenNumber = [NSNumber numberWithBool:isThreadScreen];
    _isThreadScreen = booleanIsThreadScreenNumber;
    [self setNeedsDisplay];
    [self removeAllSubviews];
    [self draw];
}

- (void)removeAllSubviews {
    for (UIView *subview in self.subviews) {
        [subview removeFromSuperview];
    }
}



- (void)drawAva:(NSString *)url {
    // Create a NSURL for the image URL
    NSURL *imageUrl = [NSURL URLWithString:url];
    
    NSMutableURLRequest *request = [[NSMutableURLRequest alloc] initWithURL:imageUrl];

    // Добавляем заголовок "Authorization" к запросу
    NSString *token = [Md getToken];
    CGFloat avaSize = [Md getAvaSize];
    NSString *authorizationHeaderValue = [NSString stringWithFormat:@"Bearer %@", token];
    [request setValue:authorizationHeaderValue forHTTPHeaderField:@"Authorization"];

    // Create a URLSession instance
    NSURLSession *session = [NSURLSession sharedSession];

    // Create a data task to download the image
    NSURLSessionDataTask *dataTask = [session dataTaskWithRequest:request completionHandler:^(NSData *data, NSURLResponse *response, NSError *error) {
        if (data) {
            // Create a UIImage from the downloaded data
            UIImage *image = [UIImage imageWithData:data];

            // Perform UI updates on the main queue
            dispatch_async(dispatch_get_main_queue(), ^{
                // Create a UIImageView for displaying the image
                UIImageView *imageView = [[UIImageView alloc] initWithImage:image];
                imageView.frame = CGRectMake(0, 0, avaSize, avaSize);
                // Создаем маску для скругления углов
                CAShapeLayer *maskLayer = [CAShapeLayer layer];
                maskLayer.path = [UIBezierPath bezierPathWithRoundedRect:imageView.bounds cornerRadius:avaSize].CGPath;
                imageView.layer.mask = maskLayer;


                // Add the UIImageView to the main view
                [self addSubview:imageView];
            });
        } else {
            NSLog(@"Error downloading image: %@", error);
        }
    }];

    
    [dataTask resume];
    return;
}


- (void)draw {
    NSMutableDictionary *data = [Md getMsgs];
    CGFloat itemAvaSize = 50.0;
    if ([data objectForKey:_msgId]) {

        NSMutableDictionary *value = [data objectForKey:_msgId];
        NSNumber *avatar = [value objectForKey:@"avatar"];
        NSNumber *replyCount = [value objectForKey:@"replyCount"];
        NSString *title = [value objectForKey:@"title"];
        NSNumber *heightTitle = [value objectForKey:@"heightTitle"];
        NSArray *labelsArray = [value objectForKey:@"labelsArray"];
        
        double doubleValueheightTitle = [heightTitle doubleValue];
        CGRect screenRect = [[UIScreen mainScreen] bounds];
        CGFloat screenWidth = screenRect.size.width;
        
        NSDictionary *theme = [Md getTheme];
        NSNumber *sizeFont = [theme objectForKey: @"textSize"];
        UIColor *textColor = [theme objectForKey: @"textColor"];
        NSString *textTypeface = @"Helvetica";
        int avatarRightPadding = [[theme objectForKey:@"avatarRightPadding"] intValue];
        
        if (![avatar  isEqual: @""] && avatar != nil) {
            [self drawAva:avatar];
        } else {
            itemAvaSize = 0;
        }
        //TITLE
        UILabel *myLabelTitle = [[UILabel alloc] initWithFrame:CGRectMake(itemAvaSize + avatarRightPadding, 0, screenWidth - itemAvaSize - avatarRightPadding, doubleValueheightTitle)];
        UIFont *fontTitle = [UIFont boldSystemFontOfSize:20.0];
        NSDictionary *attributesTitle = @{ NSFontAttributeName: fontTitle,
                                      NSForegroundColorAttributeName: textColor
                                    };
        NSMutableAttributedString *stringTitle = [[NSMutableAttributedString alloc] initWithString:title attributes:attributesTitle];
        myLabelTitle.attributedText = stringTitle;
        [self addSubview:myLabelTitle];
        //
        
       
        double y = doubleValueheightTitle;
        for (int i = 0; i < labelsArray.count; i++) {
            UILabel *l = labelsArray[i];
            UITapGestureRecognizer *tapGesture = [[UITapGestureRecognizer alloc] initWithTarget:self action:@selector(labelTapped:)];
            l.userInteractionEnabled = YES;
            [l addGestureRecognizer:tapGesture];
            UITapGestureRecognizer *tapGestureView = [[UITapGestureRecognizer alloc] initWithTarget:self action:@selector(viewTapped:)];
            tapGesture.numberOfTapsRequired = 1; // Определяем количество касаний
            [self addGestureRecognizer:tapGestureView];
            l.frame = CGRectMake(itemAvaSize + avatarRightPadding, y, l.frame.size.width, l.frame.size.height);
            y = y + l.frame.size.height;
            [self addSubview:labelsArray[i]];
        }
    
        UIFont *font = [UIFont fontWithName:textTypeface size:[sizeFont floatValue]];
        //replyCount
        if (replyCount != nil && ![replyCount  isEqual: @0] && ![_isThreadScreen boolValue]) {
            NSString *templateString = [NSString stringWithFormat:@"> %ld", [replyCount longValue]];
            CGSize textSize = [templateString sizeWithAttributes:@{NSFontAttributeName: font}];
            UILabel *replyCountLabel = [[UILabel alloc] initWithFrame:CGRectMake(screenWidth-textSize.width, y, textSize.width, textSize.width)];
            replyCountLabel.text = templateString;
            replyCountLabel.textColor = textColor;
            replyCountLabel.font = font;
            replyCountLabel.numberOfLines = 0;
            
            [self addSubview:replyCountLabel];
        }
    } else {
        NSLog(@"Not msg id: %@", _msgId);
    }
}

- (void)viewTapped:(UITapGestureRecognizer *)recognizer {
    // Обработка события нажатия на UIView
    NSMutableDictionary *data = [Md getMsgs];
    NSString *type  = [data objectForKey:@"type"];
    if (self.onHandlePress && ![type  isEqual: @"SYSTEM_MSG_TYPE"]) {
        self.onHandlePress(@{@"id": _msgId});
    }
}


- (void)labelTapped:(UITapGestureRecognizer *)gesture {
    UILabel *label = (UILabel *)gesture.view;

    CGPoint location = [gesture locationInView:label];

    NSLayoutManager *layoutManager = [[NSLayoutManager alloc] init];
    NSTextContainer *textContainer = [[NSTextContainer alloc] initWithSize:label.bounds.size];
    NSTextStorage *textStorage = [[NSTextStorage alloc] initWithAttributedString:label.attributedText];

    [layoutManager addTextContainer:textContainer];
    [textStorage addLayoutManager:layoutManager];

    NSUInteger characterIndex = [layoutManager characterIndexForPoint:location inTextContainer:textContainer fractionOfDistanceBetweenInsertionPoints:nil];

    if (characterIndex < label.attributedText.length) {
        NSRange range;
        NSURL *url = [label.attributedText attribute:NSLinkAttributeName atIndex:characterIndex effectiveRange:&range];

        if (url) {
            if (self.onHandleUrl) {
                self.onHandleUrl(@{@"url": url});
            }
        } else {
            [self viewTapped: gesture];
        }
    }
}
@end

