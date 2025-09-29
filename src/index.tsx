import {NativeModules, Platform, processColor, ColorValue} from 'react-native';
import type {MsgMaps, MDThemeNative, MDThemeCommon} from './NativeMd';
export {MDView, MDRecyclerView, MSG_TYPE, SYSTEM_MSG_TYPE} from './NativeMd';
export type {MDProps} from './NativeMd';

const LINKING_ERROR =
  "The package 'react-native-md' doesn't seem to be linked. Make sure: \n\n" +
  Platform.select({ios: "- You have run 'pod install'\n", default: ''}) +
  '- You rebuilt the app after installing the package\n' +
  '- You are not using Expo Go\n';

// @ts-expect-error
const isTurboModuleEnabled = global.__turboModuleProxy != null;

const MdModule = isTurboModuleEnabled
  ? require('./NativeMd').default
  : NativeModules.Md;

const Md = MdModule
  ? MdModule
  : new Proxy(
      {},
      {
        get() {
          throw new Error(LINKING_ERROR);
        },
      },
    );

export function parse(
  id: string,
  avatar: string,
  title: string,
  src: string,
): Promise<void> {
  return Md.parse(id, avatar, title, src);
}
export function batchParseAndMeasure(
  msgs: MsgMaps,
  width: number,
): Promise<Record<string, number>> {
  return Md.batchParseAndMeasure(msgs, width);
}

export function addElements(msgs: MsgMaps, width: number) {
  return Md.addElements(msgs, width);
}

export function batchParse(msgs: MsgMaps): Promise<void> {
  return Md.batchParse(msgs);
}

export function free(id: string) {
  return Md.free(id);
}

export function setTheme(mdTheme: MDTheme): Promise<void> {
  return Md.setTheme(parseMDTheme(mdTheme));
}

export function setToken(token: string) {
  return Md.setToken(token);
}

export type MDTheme = {
  codeBgColor: ColorValue;
  codeColor: ColorValue;
  listItemColor: ColorValue;
  linkColor: ColorValue;
  textColor: ColorValue;
  quoteColor: ColorValue;
  itemSeparatorColor: ColorValue;
  itemBgColor: ColorValue;
} & MDThemeCommon;

function parseMDTheme(theme: MDTheme): MDThemeNative {
  return {
    ...theme,
    codeColor: (processColor(theme.codeColor) as number) ?? 0,
    codeBgColor: (processColor(theme.codeBgColor) as number) ?? 0,
    listItemColor: (processColor(theme.listItemColor) as number) ?? 0,
    linkColor: (processColor(theme.linkColor) as number) ?? 0,
    textColor: (processColor(theme.textColor) as number) ?? 0,
    quoteColor: (processColor(theme.quoteColor) as number) ?? 0,
    itemSeparatorColor: (processColor(theme.itemSeparatorColor) as number) ?? 0,
    itemBgColor: (processColor(theme.itemBgColor) as number) ?? 0,
  };
}
