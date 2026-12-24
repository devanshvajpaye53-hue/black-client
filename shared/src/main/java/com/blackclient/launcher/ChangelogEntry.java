package com.blackclient.launcher;

import java.util.List;

/**
 * Release notes / announcement item displayed in the launcher Changelog panel and Home dashboard.
 */
public record ChangelogEntry(
        String version,
        String date,
        String tag,
        String title,
        List<String> highlights
) {}
