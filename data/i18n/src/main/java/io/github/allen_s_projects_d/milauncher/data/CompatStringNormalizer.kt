package io.github.allen_s_projects_d.milauncher.data

import io.github.allen_s_projects_d.milauncher.search.StringNormalizer
import org.apache.commons.lang3.StringUtils
import java.util.Locale

/**
 * Pre Android 10 StringNormalizer. Only strips accents from latin characters
 */
internal class CompatStringNormalizer: StringNormalizer  {

    override val id: String = "null"

    override fun normalize(input: String): String {
        return StringUtils.stripAccents(input.lowercase(Locale.getDefault()))
            .replace("æ", "ae")
            .replace("œ", "oe")
            .replace("ß", "ss")
    }
}