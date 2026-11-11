package com.yoshikawa.watchchecker.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.yoshikawa.watchchecker.domain.Watch;

@Mapper
public interface WatchMapper{
	@Select("""
			SELECT
				watches.id,
				watches.brand_id,
				brands.brand_name,
				watches.model_name,
				watches.drive_type,
				watches.model_number,
				watches.last_used_at,
				watches.last_maintenance_at,
				watches.battery_updated_at,
				watches.memo,
				watches.created_at
			FROM watches
			JOIN brands
			ON watches.brand_id = brands.id
			ORDER BY watches.created_at ASC
		 """)
		List<Watch> selectAll();
	
//		@Select("""
//			SELECT
//				id,
//				brand_id,
//				model_name,
//				drive_type,
//				model_number,
//				last_used_at,
//				last_maintenance_at,
//				battery_updated_at,
//				memo,
//				created_at
//			FROM watches
//		 """)
//		List<Watch> selectAll();
		
				
		
		@Insert("""
				INSERT INTO watches(
				brand_id,
				model_name,
				drive_type,
				model_number,
				last_used_at,
				last_maintenance_at,
				battery_updated_at,
				memo
				) 
				VALUES(
				#{brandId},
				#{modelName},
				#{driveType},
				#{modelNumber},
				#{lastUsedAt},
				#{lastMaintenanceAt},
				#{batteryUpdatedAt},
				#{memo}
				)
				""")
		int insert(Watch watch);
		
		@Select("""
				SELECT
					watches.id,
					watches.brand_id,
					brands.brand_name,
					watches.model_name,
					watches.drive_type,
					watches.model_number,
					watches.last_used_at,
					watches.last_maintenance_at,
					watches.battery_updated_at,
					watches.memo,
					watches.created_at
				FROM watches
				JOIN brands
				ON watches.brand_id = brands.id
				WHERE watches.id = #{id}
				""")
		Watch selectById(Integer id);	
		
		@Update("""
				UPDATE watches
				SET brand_id = #{brandId},
					model_name = #{modelName},
					drive_type = #{driveType},
					model_number = #{modelNumber},
					last_maintenance_at = #{lastMaintenanceAt},
					battery_updated_at = #{batteryUpdatedAt},
					memo = #{memo}
				WHERE id = #{id}					
				""")
		int update(Watch watch);
		
		@Delete("""
				DELETE FROM watches
				WHERE id = #{id}
				""")
		int deleteById(Integer id);
		
		//稼働記録
				@Update
				("""
					UPDATE watches
					SET last_used_at = CURRENT_DATE
					WHERE id = #{id}
				""")
				int updateLastUsedAt(Integer id);
				
		@Select("""
				SELECT
					id,
					brand_id,
					model_name,
					drive_type,
					model_number,
					last_used_at,
					last_maintenance_at,
					battery_updated_at,
					memo,
					created_at
				FROM watches
				WHERE Model_name LIKE CONCAT('%',#{modelName},'%')
				""")
				List<Watch> searchByModelName(String modelName);
}




