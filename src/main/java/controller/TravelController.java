package controller;

import dto.TravelRequestDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import service.TravelService;
import vo.Result;
import vo.TravelRecommendVO;

import java.util.Arrays;

@RestController
@RequestMapping("/api/travel")
@Validated
public class TravelController {

    @Autowired
    private TravelService travelService;

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("hello world");
    }

    @GetMapping("/search")
    public Result<String> search(
            @NotBlank(message="搜索关键词不能为空") @RequestParam("keyword") String keyword,
            @Min(value = 1,message="页码不能小于1") @RequestParam("page") Integer page,
            @Min(value = 1,message="每页数量不能小于1") @Max(value = 100,message="每页数量不能大于100") @RequestParam("size") Integer size
    ) {
        return Result.success("搜索成功");
    }

    @PostMapping("/recommend")
    public Result<TravelRecommendVO> recommend(@Validated @RequestBody TravelRequestDTO travelRequestDTO) {
        System.out.println(travelRequestDTO);
        System.out.println(travelRequestDTO.getCity());
        System.out.println(travelRequestDTO.getDays());
        System.out.println(travelRequestDTO.getBudget());
        TravelRecommendVO travelRecommendVO = travelService.recommend(travelRequestDTO.getCity(), travelRequestDTO.getDays(), travelRequestDTO.getBudget());
        return Result.<TravelRecommendVO>success(travelRecommendVO);
    }
}