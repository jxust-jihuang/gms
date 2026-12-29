package com.jxust.gms.mapper;

import com.jxust.gms.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MajorMapper {

    List<Major> selectList(@Param("collegeId") Long collegeId);

    Major selectById(@Param("majorId") Long majorId);

    int countByCodeExcept(@Param("majorCode") String majorCode, @Param("majorId") Long majorId);

    int insert(Major major);

    int update(Major major);

    int deleteById(@Param("majorId") Long majorId);

    int countClasses(@Param("majorId") Long majorId);
}
