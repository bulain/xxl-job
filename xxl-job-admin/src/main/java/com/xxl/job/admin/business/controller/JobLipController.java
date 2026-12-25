package com.xxl.job.admin.business.controller;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.xxl.job.admin.business.mapper.XxlJobGroupMapper;
import com.xxl.job.admin.business.mapper.XxlJobInfoMapper;
import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.model.XxlJobInfo;
import com.xxl.job.admin.business.scheduler.config.XxlJobAdminBootstrap;
import com.xxl.job.admin.business.service.XxlJobService;
import com.xxl.job.admin.framework.constant.Consts;
import com.xxl.job.core.constant.Const;
import com.xxl.sso.core.model.LoginInfo;
import com.xxl.tool.json.GsonTool;
import com.xxl.tool.response.Response;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Created by lip team on 2023-05-19.
 */
@Controller
@RequestMapping("/lip")
public class JobLipController {
    private static final Gson GSON = new Gson();
    private static final Type PARAM_MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final int MAX_REQUEST_BODY_LENGTH = 1024 * 1024;

    @Resource
    private XxlJobGroupMapper xxlJobGroupMapper;
    @Resource
    private XxlJobInfoMapper xxlJobInfoMapper;
    @Resource
    private XxlJobService xxlJobService;

    @RequestMapping("/{uri}")
    @ResponseBody
    public Response<String> lip(HttpServletRequest request, @PathVariable("uri") String uri, @RequestBody(required = false) String data) {

        // valid
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return Response.ofFail("invalid request, HttpMethod not support.");
        }
        if (uri == null || uri.isEmpty()) {
            return Response.ofFail("invalid request, uri-mapping empty.");
        }

        String accessToken = XxlJobAdminBootstrap.getInstance().getAccessToken();
        if (accessToken != null && !accessToken.isEmpty()) {
            String token = request.getHeader(Const.XXL_JOB_ACCESS_TOKEN);
            if (!accessToken.equals(token)) {
                return Response.ofFail("The access token is wrong.");
            }
        }

        // valid request body
        if (data == null || data.trim().isEmpty()) {
            return Response.ofFail("invalid request, request body empty.");
        }
        if (data.length() > MAX_REQUEST_BODY_LENGTH) {
            return Response.ofFail("invalid request, request body too large.");
        }
        JsonElement jsonElement;
        try {
            jsonElement = JsonParser.parseString(data);
        } catch (JsonParseException e) {
            return Response.ofFail("invalid request, request body error");
        }
        if (!jsonElement.isJsonObject()) {
            return Response.ofFail("invalid request, request body error");
        }
        JsonObject jsonObject = jsonElement.getAsJsonObject();

        // login info
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setRoleList(Collections.singletonList(Consts.ADMIN_ROLE));

        // services mapping
        try {
            switch (uri) {
                case "findGroupList": {
                    Map<String, String> params = parseParams(jsonObject);
                    String appname = params.get("appname");
                    if (appname == null || appname.trim().isEmpty()) {
                        return Response.ofFail("parameter 【appname】 error");
                    }
                    List<XxlJobGroup> list = xxlJobGroupMapper.findList(appname.trim());
                    String json = GSON.toJson(list);
                    return Response.ofSuccess(json);
                }

                case "update": {
                    XxlJobInfo xxlJobInfo = GsonTool.fromJsonElement(jsonObject, XxlJobInfo.class);
                    if (xxlJobInfo == null) {
                        return Response.ofFail("invalid request, request body error");
                    }
                    return xxlJobService.update(xxlJobInfo, loginInfo);
                }

                case "add": {
                    XxlJobInfo xxlJobInfo = GsonTool.fromJsonElement(jsonObject, XxlJobInfo.class);
                    if (xxlJobInfo == null) {
                        return Response.ofFail("invalid request, request body error");
                    }
                    return xxlJobService.add(xxlJobInfo, loginInfo);
                }

                case "remove": {
                    Map<String, String> params = parseParams(jsonObject);
                    int id = parseInt(params.get("id"));
                    if (id <= 0) {
                        return Response.ofFail("parameter 【id】 error");
                    }
                    return xxlJobService.remove(id, loginInfo);
                }

                case "stop": {
                    Map<String, String> params = parseParams(jsonObject);
                    int id = parseInt(params.get("id"));
                    if (id <= 0) {
                        return Response.ofFail("parameter 【id】 error");
                    }
                    return xxlJobService.stop(id, loginInfo);
                }

                case "start": {
                    Map<String, String> params = parseParams(jsonObject);
                    int id = parseInt(params.get("id"));
                    if (id <= 0) {
                        return Response.ofFail("parameter 【id】 error");
                    }
                    return xxlJobService.start(id, loginInfo);
                }

                case "findInfoList": {
                    Map<String, String> params = parseParams(jsonObject);
                    int jobGroup = parseInt(params.get("jobGroup"));
                    if (jobGroup <= 0) {
                        return Response.ofFail("parameter 【jobGroup】 error");
                    }

                    List<XxlJobInfo> list = xxlJobInfoMapper.findList(
                            jobGroup,
                            parseInt(params.get("triggerStatus")),
                            params.get("jobDesc"),
                            params.get("executorHandler"),
                            params.get("author"));

                    String json = GSON.toJson(list);
                    return Response.ofSuccess(json);
                }
                default:
                    return Response.ofFail("invalid request, uri-mapping(" + uri + ") not found.");
            }
        } catch (JsonParseException e) {
            return Response.ofFail("invalid request, request body error");
        }
    }

    private Map<String, String> parseParams(JsonObject jsonObject) {
        Map<String, String> params = GSON.fromJson(jsonObject, PARAM_MAP_TYPE);
        return params != null ? params : Collections.emptyMap();
    }

    private int parseInt(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

}
