import Testing
@testable import nuphos_ios

/// Which Chinese characters a dictated take lands in.
struct VoiceScriptTests {
    private let spoken = "我们用 GitHub 发布软件"
    private let traditional = "我們用 GitHub 發佈軟件"

    @Test(arguments: [["zh-Hans"], ["zh-Hans-HK"], ["zh-CN"], ["en-US", "zh-Hans-US"], ["zh-Hans-CN", "zh-Hant-TW"]])
    func keepsSimplified(preferred: [String]) {
        #expect(Whisper.chineseScript(spoken, preferred: preferred, region: "TW") == spoken)
    }

    @Test(arguments: [["zh-Hant"], ["zh-Hant-CN"], ["zh-TW"], ["zh-HK"], ["zh-MO"], ["en-US", "zh-Hant-TW", "zh-Hans-CN"]])
    func convertsToTraditional(preferred: [String]) {
        #expect(Whisper.chineseScript(spoken, preferred: preferred, region: "US") == traditional)
    }

    @Test(arguments: ["TW", "HK", "MO"])
    func convertsInTraditionalRegionWithoutChinese(region: String) {
        #expect(Whisper.chineseScript(spoken, preferred: ["en-\(region)"], region: region) == traditional)
    }

    @Test(arguments: ["US", "CN", "SG", "JP", nil])
    func keepsTranscriptElsewhereWithoutChinese(region: String?) {
        #expect(Whisper.chineseScript(spoken, preferred: ["en-US"], region: region) == spoken)
    }

    @Test func aChoiceOverridesLanguagesAndRegion() {
        #expect(Whisper.chineseScript(spoken, preferred: ["zh-Hans"], region: "CN", choice: .traditional) == traditional)
        #expect(Whisper.chineseScript(traditional, preferred: ["zh-Hant-TW"], region: "TW", choice: .simplified) == spoken)
    }

    @Test(arguments: ["显著提高", "我们用 GitHub 发布软件", "乾隆时期", "乾隆", "慰藉", "我在大阪", "他在摔跤"])
    func theSimplifiedChoiceLeavesSimplifiedTextAsHeard(text: String) {
        #expect(Whisper.chineseScript(text, preferred: [], region: "US", choice: .simplified) == text)
    }

    @Test(arguments: zip(["请打开設定", "显著提高，請看", "台灣"], ["请打开设定", "显著提高，请看", "台湾"]))
    func theSimplifiedChoiceConvertsAMixedTake(heard: String, expected: String) {
        #expect(Whisper.chineseScript(heard, preferred: [], region: "US", choice: .simplified) == expected)
    }
}
