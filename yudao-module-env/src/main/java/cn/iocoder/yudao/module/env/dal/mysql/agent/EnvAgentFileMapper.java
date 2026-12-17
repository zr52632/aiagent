package cn.iocoder.yudao.module.env.dal.mysql.agent;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.env.dal.dataobject.agent.EnvAgentFileDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 智能助手上传文件 Mapper
 * 作用：上传文件解析结果的写入与按主键读取
 */
@Mapper
public interface EnvAgentFileMapper extends BaseMapperX<EnvAgentFileDO> {
}
