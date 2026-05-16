package com.ydstadium.vo;

import com.ydstadium.entity.ScoreRecord;
import lombok.Data;

@Data
public class ScoreRecordVO extends ScoreRecord {
    private String memberName;
    private String competitionName;
    private Integer score;
}
