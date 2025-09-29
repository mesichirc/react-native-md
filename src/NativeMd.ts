import type {NativeSyntheticEvent, TurboModule, ViewProps} from 'react-native';
import {TurboModuleRegistry, requireNativeComponent} from 'react-native';

export type MsgMetadataType = 0 | 1;
export type FileMeta = {
  type: 1;
  id: string;
};
export type ImgMeta = {
  type: 0;
  url: string;
  width: number;
  height: number;
};
export type MsgMetadata = ImgMeta | FileMeta;

export const MSG_TYPE = 'MSG_TYPE' as const;
export const SYSTEM_MSG_TYPE = 'SYSTEM_MSG_TYPE' as const;

export type MsgMap = {
  type: typeof MSG_TYPE;
  id: string;
  avatar: string;
  title: string;
  replyCount: number;
  src: string;
  imgs?: ImgMeta[];
  files?: FileMeta[];
};
export type MDThemeCommon = {
  h1: number;
  h2: number;
  h3: number;
  h4: number;
  h5: number;
  h6: number;
  textSize: number;
  codeTypeface?: string;
  textTypeface?: string;
  codePadding: number;
  blockMargin: number;
  gapWidth: number;
  avatarRightPadding: number;
  itemSeparatorHeight: number;
};
export type MDThemeNative = {
  codeBgColor: number;
  codeColor: number;
  listItemColor: number;
  linkColor: number;
  textColor: number;
  quoteColor: number;
  itemSeparatorColor: number;
  itemBgColor: number;
} & MDThemeCommon;

export type SystemMsgMap = {
  id: string;
  src: string;
  type: typeof SYSTEM_MSG_TYPE;
  title: string;
};

export type MsgMaps = (MsgMap | SystemMsgMap)[];

export interface Spec extends TurboModule {
  setTheme(theme: MDThemeNative): Promise<void>;
  parse(id: string, avatar: string, title: string, src: string): Promise<void>;
  batchParse(msgs: MsgMaps): Promise<void>;
  batchParseAndMeasure(msgs: MsgMaps, width: number): Promise<void>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('Md');

export type MDProps = {
  id: string;
  onHandleUrl: (url: NativeSyntheticEvent<{url: string}>) => void;
  onHandleFile: (id: string) => void;
  handlePress?: (id: NativeSyntheticEvent<{id: string}>) => void;
  onHandlePress?: (id: NativeSyntheticEvent<{id: string}>) => void;
  isThreadScreen?: boolean;
} & ViewProps;
export const MDView = requireNativeComponent<MDProps>('RCTMarkdownView');
export type MDRecyclerViewProps = {
  ids: string[];
  isPrevFetching: boolean;
  onHandleUrl?: (event: {nativeEvent: {url: string}}) => void;
  onHandleFile?: (id: string) => void;
  fetchMore?: () => void;
} & ViewProps;

export const MDRecyclerView = requireNativeComponent<MDRecyclerViewProps>(
  'RCTMarkdownRecyclerView',
);
