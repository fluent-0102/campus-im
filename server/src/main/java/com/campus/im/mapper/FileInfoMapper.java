package com.campus.im.mapper;

import com.campus.im.entity.FileInfo;
import org.apache.ibatis.annotations.*;

/**
 * 文件信息 Mapper 接口
 * <p>
 * 提供文件信息表的数据库操作方法。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Mapper
public interface FileInfoMapper {

    /**
     * 插入文件信息
     *
     * @param fileInfo 文件信息对象
     * @return 影响行数
     */
    @Insert("INSERT INTO file_info(file_id, file_name, file_path, file_size, file_md5, from_user_id, to_user_id) " +
            "VALUES(#{fileId}, #{fileName}, #{filePath}, #{fileSize}, #{fileMd5}, #{fromUserId}, #{toUserId})")
    int insert(FileInfo fileInfo);

    /**
     * 根据文件ID查询文件信息
     *
     * @param fileId 文件唯一ID
     * @return 文件信息对象
     */
    @Select("SELECT * FROM file_info WHERE file_id = #{fileId}")
    FileInfo findByFileId(String fileId);

    /**
     * 更新文件MD5
     *
     * @param fileId  文件ID
     * @param fileMd5 MD5值
     * @return 影响行数
     */
    @Update("UPDATE file_info SET file_md5 = #{fileMd5} WHERE file_id = #{fileId}")
    int updateMd5(@Param("fileId") String fileId, @Param("fileMd5") String fileMd5);

    /**
     * 更新文件路径（合并分块后更新）
     *
     * @param fileId   文件ID
     * @param filePath 文件路径
     * @return 影响行数
     */
    @Update("UPDATE file_info SET file_path = #{filePath} WHERE file_id = #{fileId}")
    int updateFilePath(@Param("fileId") String fileId, @Param("filePath") String filePath);
}
