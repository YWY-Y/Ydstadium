package com.ydstadium.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ydstadium.common.Result;
import com.ydstadium.entity.ScoreRecord;
import com.ydstadium.entity.Member;
import com.ydstadium.entity.Competition;
import com.ydstadium.service.ScoreRecordService;
import com.ydstadium.service.MemberService;
import com.ydstadium.service.CompetitionService;
import com.ydstadium.vo.ScoreRecordVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Api(tags = "成绩管理")
@RestController
@RequestMapping("/api/score")
public class ScoreRecordController {

    @Autowired
    private ScoreRecordService scoreRecordService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CompetitionService competitionService;

    @ApiOperation("分页查询(排行榜)")
    @GetMapping("/page")
    public Result<Page<ScoreRecordVO>> page(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @RequestParam(required = false) Long memberId,
                                            @RequestParam(required = false) String scoreType) {
        LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(memberId != null, ScoreRecord::getMemberId, memberId);
        wrapper.eq(scoreType != null && !scoreType.isEmpty(), ScoreRecord::getScoreType, scoreType);
        wrapper.orderByDesc(ScoreRecord::getScoreValue).orderByAsc(ScoreRecord::getId);
        Page<ScoreRecord> scorePage = scoreRecordService.page(new Page<>(page, pageSize), wrapper);

        Map<Long, String> memberMap = memberService.list().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
        Map<Long, String> compMap = competitionService.list().stream().collect(Collectors.toMap(Competition::getId, Competition::getName, (a, b) -> a));

        Page<ScoreRecordVO> voPage = new Page<>(scorePage.getCurrent(), scorePage.getSize(), scorePage.getTotal());
        List<ScoreRecordVO> voList = scorePage.getRecords().stream().map(s -> {
            ScoreRecordVO vo = new ScoreRecordVO();
            vo.setId(s.getId());
            vo.setMemberId(s.getMemberId());
            vo.setCompetitionId(s.getCompetitionId());
            vo.setScoreType(s.getScoreType());
            vo.setScoreValue(s.getScoreValue());
            vo.setRecordTime(s.getRecordTime());
            vo.setMemberName(memberMap.getOrDefault(s.getMemberId(), ""));
            vo.setCompetitionName(s.getCompetitionId() != null ? compMap.getOrDefault(s.getCompetitionId(), "") : "日常训练");
            vo.setScore(s.getScoreValue());
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @ApiOperation("获取所有成绩类型")
    @GetMapping("/types")
    public Result<List<String>> getTypes() {
        return Result.success(scoreRecordService.list().stream()
                .map(ScoreRecord::getScoreType)
                .distinct()
                .collect(Collectors.toList()));
    }

    @ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<ScoreRecord> getById(@PathVariable Long id) {
        return Result.success(scoreRecordService.getById(id));
    }

    @ApiOperation("新增")
    @PostMapping
    public Result<Boolean> save(@RequestBody ScoreRecord scoreRecord) {
        return Result.success(scoreRecordService.save(scoreRecord));
    }

    @ApiOperation("修改")
    @PutMapping
    public Result<Boolean> update(@RequestBody ScoreRecord scoreRecord) {
        return Result.success(scoreRecordService.updateById(scoreRecord));
    }

    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(scoreRecordService.removeById(id));
    }
}
