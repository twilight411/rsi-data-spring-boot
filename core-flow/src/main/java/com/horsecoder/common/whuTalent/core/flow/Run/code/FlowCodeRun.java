package com.horsecoder.common.whuTalent.core.flow.Run.code;

import cc.eamon.open.flow.core.FlowEngine;
import cc.eamon.open.flow.core.stereotype.Flow;
import cc.eamon.open.flow.spring.FlowComponent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;


/**
 * 运行
 * @com.horsecoder.common.whuTalent.dataTesting.core/FLOW_RUN
 * <p>
 * Author: horsecoder
 * Email: eamon@horsecoder.com
 */
@FlowComponent
public class FlowCodeRun {

    /**
     * 运行
     * FLOW_CODE_RUN
     *
     * @param structure 结构
     * @result result 结果
     */
    @Flow("FLOW_CODE_RUN")
    public void flowCodeRun(String structure) throws IOException {
        ObjectMapper json = new ObjectMapper();
        JsonNode diagram = json.readTree(structure);
        JsonNode elements = diagram.path("elements");
        JsonNode links = diagram.path("links");
        if (!elements.isArray() || !links.isArray()) {
            throw new IllegalArgumentException("structure must contain elements and links arrays");
        }
        String summary = json.createObjectNode()
                .put("diagramId", diagram.path("id").asText())
                .put("nodeCount", elements.size())
                .put("linkCount", links.size())
                .toString();
        FlowEngine.instance().register("result", summary);
    }
}
