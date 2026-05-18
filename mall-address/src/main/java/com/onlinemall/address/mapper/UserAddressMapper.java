package com.onlinemall.address.mapper;

import com.onlinemall.address.entity.UserAddress;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 地址表 MyBatis 接口。
 * <p>所属模块：收货地址服务：用户地址 CRUD，供下单快照。
 */
@Mapper
public interface UserAddressMapper {

    @Select(
            "SELECT id, user_id AS userId, receiver_name AS receiverName, phone, province, city, district, "
                    + "detail_line AS detailLine, is_default AS isDefault, created_at AS createdAt, updated_at AS updatedAt "
                    + "FROM user_address WHERE user_id = #{userId} ORDER BY is_default DESC, id DESC")
    /**
     * 查询 ByUserId 列表。
     */
    List<UserAddress> listByUserId(@Param("userId") long userId);

    /**
     * 业务方法：Param。
     */
    @Select(
            "SELECT id, user_id AS userId, receiver_name AS receiverName, phone, province, city, district, "
                    + "detail_line AS detailLine, is_default AS isDefault, created_at AS createdAt, updated_at AS updatedAt "
                    + "FROM user_address WHERE id = #{id} AND user_id = #{userId}")
    /**
     * 按条件查询 ByIdAndUser。
     */
    UserAddress findByIdAndUser(@Param("id") long id, @Param("userId") long userId);

    /**
     * 业务方法：insert。
     */
    @Insert(
            "INSERT INTO user_address (user_id, receiver_name, phone, province, city, district, detail_line, is_default) "
                    + "VALUES (#{userId}, #{receiverName}, #{phone}, #{province}, #{city}, #{district}, #{detailLine}, #{isDefault})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAddress row);

    /**
     * 更新 ByIdAndUser。
     */
    @Update(
            "UPDATE user_address SET receiver_name = #{receiverName}, phone = #{phone}, province = #{province}, "
                    + "city = #{city}, district = #{district}, detail_line = #{detailLine}, is_default = #{isDefault}, "
                    + "updated_at = CURRENT_TIMESTAMP WHERE id = #{id} AND user_id = #{userId}")
    int updateByIdAndUser(UserAddress row);

    @Delete("DELETE FROM user_address WHERE id = #{id} AND user_id = #{userId}")
    /**
     * 删除 ByIdAndUser。
     */
    int deleteByIdAndUser(@Param("id") long id, @Param("userId") long userId);

    @Update("UPDATE user_address SET is_default = 0 WHERE user_id = #{userId}")
    /**
     * 业务方法：clearDefaultForUser。
     */
    int clearDefaultForUser(@Param("userId") long userId);

    @Update("UPDATE user_address SET is_default = 1, updated_at = CURRENT_TIMESTAMP WHERE id = #{id} AND user_id = #{userId}")
    /**
     * 设置 Default。
     */
    int setDefault(@Param("id") long id, @Param("userId") long userId);

    @Select("SELECT COUNT(1) FROM user_address WHERE user_id = #{userId}")
    /**
     * 业务方法：countByUserId。
     */
    int countByUserId(@Param("userId") long userId);
}
