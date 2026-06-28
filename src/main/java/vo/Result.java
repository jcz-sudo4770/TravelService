package vo;

import lombok.Data;

@Data
public class Result<T> {
    //    响应码
    private Integer code;
    //    响应信息
    private String msg;
    //    响应数据
    private T data;
    /**
     * 成功返回
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    /**
     * 失败返回
     * @param msg 失败信息
     */
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }

}
