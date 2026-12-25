package com.xxl.job.admin.business.mapper;

import com.xxl.job.admin.business.model.XxlJobInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * job info
 * @author xuxueli 2016-1-12 18:03:45
 */
@Mapper
public interface XxlJobInfoMapper {

	public List<XxlJobInfo> pageList(@Param("offset") int offset,
									 @Param("pagesize") int pagesize,
									 @Param("jobGroup") int jobGroup,
									 @Param("triggerStatus") int triggerStatus,
									 @Param("jobDesc") String jobDesc,
									 @Param("executorHandler") String executorHandler,
									 @Param("author") String author);
	public int pageListCount(@Param("offset") int offset,
							 @Param("pagesize") int pagesize,
							 @Param("jobGroup") int jobGroup,
							 @Param("triggerStatus") int triggerStatus,
							 @Param("jobDesc") String jobDesc,
							 @Param("executorHandler") String executorHandler,
							 @Param("author") String author);
	
	public int save(XxlJobInfo info);

	public XxlJobInfo loadById(@Param("id") int id);
	
	public int update(XxlJobInfo xxlJobInfo);
	
	public int delete(@Param("id") long id);

	public List<XxlJobInfo> getJobsByGroup(@Param("jobGroup") int jobGroup);

	public int findAllCount();

	/**
	 * find schedule job, limit "trigger_status = 1"
	 *
	 * @param maxNextTime
	 * @param pagesize
	 * @return
	 */
	public List<XxlJobInfo> scheduleJobQuery(@Param("maxNextTime") long maxNextTime, @Param("pagesize") int pagesize );

	/**
	 * update schedule job
	 *
	 * 	1、can only update "trigger_status = 1", Avoid stopping tasks from being opened
	 * 	2、valid "triggerStatus gte 0", filter illegal state
	 *
	 * @param xxlJobInfo
	 * @return
	 */
	public int scheduleUpdate(XxlJobInfo xxlJobInfo);

	/**
	 * batch update job info
	 *
	 * @param jobInfoList
	 * @return
	 */
	public int scheduleBatchUpdate(@Param("list") List<XxlJobInfo> jobInfoList);

	/**
	 * find job info list by condition, order by id desc
	 *
	 * 	1、valid "jobGroup gt 0", skip group filter otherwise
	 * 	2、valid "triggerStatus gte 0", skip status filter otherwise
	 * 	3、jobDesc、executorHandler、author use fuzzy match ("like '%xxx%'"), skip when null or empty
	 *
	 * @param jobGroup job group id, effective when greater than 0
	 * @param triggerStatus trigger status (0: stop, 1: running), effective when greater than or equal to 0
	 * @param jobDesc job description, fuzzy match
	 * @param executorHandler executor handler, fuzzy match
	 * @param author author, fuzzy match
	 * @return job info list, order by id desc
	 */
	public List<XxlJobInfo> findList(int jobGroup, int triggerStatus, String jobDesc, String executorHandler, String author);

}
