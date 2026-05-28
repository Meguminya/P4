package cn.edu.swu.je.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

@Service
public class SensitiveWordService {

    @Value("${sensitive.words:赌博,色情,毒品,诈骗,传销,暴力,恐怖,反动,邪教,私教,加微信,私下交易}")
    private String sensitiveWordsConfig;

    private List<String> sensitiveWords;

    @PostConstruct
    public void init() {
        sensitiveWords = Arrays.asList(sensitiveWordsConfig.split(","));
    }

    public boolean containsSensitiveWords(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String lowerText = text.toLowerCase();
        return sensitiveWords.stream().anyMatch(lowerText::contains);
    }

    public List<String> getMatchedWords(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        String lowerText = text.toLowerCase();
        return sensitiveWords.stream()
                .filter(lowerText::contains)
                .toList();
    }
}
