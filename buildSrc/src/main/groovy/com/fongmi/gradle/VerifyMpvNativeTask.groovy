package com.fongmi.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

abstract class VerifyMpvNativeTask extends DefaultTask {

    // aar 不入库（.gitignore lib-*.aar），CI 上可能缺失；
    // mpv/ffmpeg 是运行时按需下载的模块，不进 APK，因此缺失时跳过校验而不是构建失败。
    @Internal
    abstract RegularFileProperty getMpvArchive()

    @Internal
    abstract RegularFileProperty getFfmpegArchive()

    @Input
    abstract ListProperty<String> getAbis()

    @TaskAction
    void verifyNativeLibraries() {
        def mpv = mpvArchive.getOrNull()?.asFile
        def ff = ffmpegArchive.getOrNull()?.asFile
        if (mpv == null || ff == null || !mpv.exists() || !ff.exists()) {
            logger.warn("Skip mpv/ffmpeg native verification: aar missing (runtime module is downloaded on demand)")
            return
        }
        for (def abi : abis.get()) MpvNativeLibraries.hostLibraries(mpv, ff, abi)
    }
}
