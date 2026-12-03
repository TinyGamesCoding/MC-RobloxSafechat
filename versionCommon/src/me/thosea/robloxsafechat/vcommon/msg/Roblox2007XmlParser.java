package me.thosea.robloxsafechat.vcommon.msg;

import me.thosea.robloxsafechat.vcommon.entry.SafechatChat;
import me.thosea.robloxsafechat.vcommon.entry.SafechatEntry;
import me.thosea.robloxsafechat.vcommon.entry.SafechatGroup;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

// tag name roblox
public final class Roblox2007XmlParser {
	private Roblox2007XmlParser() {}

	public static SafechatGroup parse(String name, Element document) {
		return SafechatGroup.of(name, parseChildren(document));
	}

	private static List<SafechatEntry> parseChildren(Element root) {
		List<SafechatEntry> result = new ArrayList<>();
		NodeList list = root.getChildNodes();
		for(int i = 0; i < list.getLength(); i++) {
			if(!((list.item(i)) instanceof Element element)) {
				continue;
			}
			String tag = element.getTagName();
			if("External".equals(tag)) {
				continue; // seems to be useless
			} else if(!"utterance".equals(tag)) {
				throw new IllegalStateException("Unknown tag " + tag);
			} else if(element.getChildNodes().getLength() == 0) {
				throw new IllegalStateException("Missing text in utterance");
			}
			String text = element.getFirstChild().getTextContent().strip();
			if(element.getChildNodes().getLength() == 1) {
				result.add(SafechatChat.of(text));
			} else {
				result.add(SafechatGroup.of(text, parseChildren(element)));
			}
		}
		return result;
	}
}