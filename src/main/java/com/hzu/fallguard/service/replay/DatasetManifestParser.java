package com.hzu.fallguard.service.replay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hzu.fallguard.entity.DatasetManifest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据集元数据解析器：只读解析 mm-ADL split.json 的分组、协议、受试者与录音条数。
 */
@Component
public class DatasetManifestParser {

    private static final String DATASET_NAME = "mm-ADL";

    @Value("${fallguard.replay.dataset-dir}")
    private String datasetDir;

    @Value("${fallguard.replay.manifest-file:split.json}")
    private String manifestFile;

    public List<DatasetManifest> parse() throws IOException {
        Path path = Paths.get(datasetDir, manifestFile);
        if (!Files.exists(path)) {
            throw new IOException("数据集元数据文件不存在: " + path);
        }
        String raw = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        JSONObject root = JSON.parseObject(raw);
        String sourceUrl = root.getString("source_url");
        String sourceSha256 = root.getString("source_sha256");
        JSONObject groups = root.getJSONObject("groups");

        List<DatasetManifest> result = new ArrayList<>();
        for (String splitGroup : groups.keySet()) {
            JSONObject group = groups.getJSONObject(splitGroup);
            String subjectIds = joinSubjects(group.getJSONArray("subjects"));
            JSONObject protocols = group.getJSONObject("protocols");
            for (String protocol : protocols.keySet()) {
                DatasetManifest manifest = new DatasetManifest();
                manifest.setDatasetName(DATASET_NAME);
                manifest.setSourceUrl(sourceUrl);
                manifest.setSourceSha256(sourceSha256);
                manifest.setSplitGroup(splitGroup);
                manifest.setProtocol(protocol);
                manifest.setSubjectIds(subjectIds);
                manifest.setRecordingCount(protocols.getInteger(protocol));
                result.add(manifest);
            }
        }
        return result;
    }

    private String joinSubjects(JSONArray subjects) {
        if (subjects == null || subjects.isEmpty()) {
            return StringUtils.EMPTY;
        }
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < subjects.size(); i++) {
            ids.add(subjects.getString(i));
        }
        return StringUtils.join(ids, ",");
    }
}
