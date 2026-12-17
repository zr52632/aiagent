package cn.iocoder.yudao.module.env.dal.mysql.agent;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.env.dal.dataobject.agent.EnvAgentMessageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能助手会话消息 Mapper
 * 作用：会话消息写入与按用户+会话读取最近若干条历史
 */
@Mapper
public interface EnvAgentMessageMapper extends BaseMapperX<EnvAgentMessageDO> {

    /** 作用：按用户+会话取最近 limit 条消息，按主键倒序（新→旧），供组装多轮上下文 */
    default List<EnvAgentMessageDO> selectRecentList(Long userId, String conversationId, int limit) {
        return selectList(new LambdaQueryWrapperX<EnvAgentMessageDO>()
                .eq(EnvAgentMessageDO::getUserId, userId)
                .eq(EnvAgentMessageDO::getConversationId, conversationId)
                .orderByDesc(EnvAgentMessageDO::getId)
                .last("LIMIT " + limit));
    }

}
