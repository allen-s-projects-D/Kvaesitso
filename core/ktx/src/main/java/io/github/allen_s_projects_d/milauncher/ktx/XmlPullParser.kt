package io.github.allen_s_projects_d.milauncher.ktx

import android.util.Log
import org.xmlpull.v1.XmlPullParser

fun XmlPullParser.skipToNextTag(): Boolean {
    while (next() != XmlPullParser.END_DOCUMENT) {
        if (eventType == XmlPullParser.START_TAG) {
            return true
        }
    }
    return false
}