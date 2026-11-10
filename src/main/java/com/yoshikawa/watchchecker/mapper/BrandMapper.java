package com.yoshikawa.watchchecker.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.yoshikawa.watchchecker.domain.Brand;

@Mapper
public interface BrandMapper {
@Select("""
		SELECT
		id,
		brand_name AS brandName
		FROM brands
		ORDER BY id ASC
		""")
List<Brand> selectAll();
}
