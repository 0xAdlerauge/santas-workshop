package io.github.adlerauge.workshop.render;

import io.github.adlerauge.workshop.model.BulbSnapshot;
import io.github.adlerauge.workshop.model.SleighSnapshot;
import io.github.adlerauge.workshop.model.WorkshopSnapshot;

import java.util.List;

public class JsonRenderer implements SnapshotRenderer {

    @Override
    public String render(WorkshopSnapshot snapshot) {
        StringBuilder sb = new StringBuilder();
        SleighSnapshot s = snapshot.sleigh();

        sb.append("{");
        sb.append("\"elfCount\":").append(snapshot.elfCount()).append(",");
        sb.append("\"lettersWaiting\":").append(snapshot.lettersWaiting()).append(",");
        sb.append("\"sleigh\":{")
                .append("\"loaded\":").append(s.loaded()).append(",")
                .append("\"capacity\":").append(s.capacity()).append(",")
                .append("\"delivered\":").append(s.delivered()).append(",")
                .append("\"flying\":").append(s.flying()).append(",")
                .append("\"flightFrame\":").append(s.flightFrame())
                .append("},");

        sb.append("\"bulbs\":[");
        List<BulbSnapshot> bulbs = snapshot.bulbs();
        for (int i = 0; i < bulbs.size(); i++) {
            BulbSnapshot b = bulbs.get(i);
            sb.append("{")
                    .append("\"row\":").append(b.row()).append(",")
                    .append("\"col\":").append(b.col()).append(",")
                    .append("\"on\":").append(b.on()).append(",")
                    .append("\"color\":\"").append(b.color().name()).append("\"")
                    .append("}");
            if (i < bulbs.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]}");

        return sb.toString();
    }
}