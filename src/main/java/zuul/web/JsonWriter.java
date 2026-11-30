package zuul.web;

import java.util.List;
import java.util.Map;

/**
 * 极简 JSON 序列化器：只覆盖本项目用到的 Map / List / 字符串 / 数字 / 布尔 / null。
 *
 * <p>项目不引入任何第三方依赖，因此这里用几十行代码完成序列化，
 * 既能满足接口需要，也不会给构建增加负担。</p>
 *
 * @author JiYun128
 * @version 1.0
 */
public final class JsonWriter
{
    private JsonWriter()
    {
    }

    /**
     * 把对象序列化为 JSON 文本。
     *
     * @param value 待序列化的对象
     * @return JSON 文本
     */
    public static String write(Object value)
    {
        StringBuilder out = new StringBuilder();
        append(out, value);
        return out.toString();
    }

    private static void append(StringBuilder out, Object value)
    {
        if (value == null) {
            out.append("null");
        }
        else if (value instanceof String) {
            appendString(out, (String) value);
        }
        else if (value instanceof Number || value instanceof Boolean) {
            out.append(value.toString());
        }
        else if (value instanceof Map) {
            appendMap(out, (Map<?, ?>) value);
        }
        else if (value instanceof List) {
            appendList(out, (List<?>) value);
        }
        else {
            appendString(out, value.toString());
        }
    }

    private static void appendMap(StringBuilder out, Map<?, ?> map)
    {
        out.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            appendString(out, String.valueOf(entry.getKey()));
            out.append(':');
            append(out, entry.getValue());
        }
        out.append('}');
    }

    private static void appendList(StringBuilder out, List<?> list)
    {
        out.append('[');
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                out.append(',');
            }
            append(out, list.get(i));
        }
        out.append(']');
    }

    private static void appendString(StringBuilder out, String text)
    {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    }
                    else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }
}
