package com.onlinemall.payment.mapper;

import com.onlinemall.payment.entity.PayOrder;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 支付单 MyBatis 访问：按用户查询、乐观更新状态。
 * <p>所属模块：支付服务：假支付单、Seata 全局事务扣库存、订单超时关单。
 */
@Mapper
public interface PayOrderMapper {

    @Insert(
            "INSERT INTO pay_order (user_id, amount, currency, status, cart_snapshot_json, address_snapshot_json, out_trade_no) "
                    + "VALUES (#{userId}, #{amount}, #{currency}, #{status}, #{cartSnapshotJson}, #{addressSnapshotJson}, #{outTradeNo})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    /**
     * 业务方法：insert。
     */
    int insert(PayOrder row);

    /**
     * 业务方法：Param。
     */
    @Select(
            "SELECT id, user_id AS userId, amount, currency, status, cart_snapshot_json AS cartSnapshotJson, "
                    + "address_snapshot_json AS addressSnapshotJson, out_trade_no AS outTradeNo, paid_at AS paidAt, "
                    + "created_at AS createdAt, updated_at AS updatedAt "
                    + "FROM pay_order WHERE user_id = #{userId} ORDER BY id DESC")
    /**
     * 查询 ByUserId 列表。
     */
    List<PayOrder> listByUserId(@Param("userId") long userId);

    @Select(
            "SELECT id, user_id AS userId, amount, currency, status, cart_snapshot_json AS cartSnapshotJson, "
                    + "address_snapshot_json AS addressSnapshotJson, out_trade_no AS outTradeNo, paid_at AS paidAt, "
                    + "created_at AS createdAt, updated_at AS updatedAt "
                    + "FROM pay_order WHERE id = #{id}")
    /**
     * 按条件查询 ById。
     */
    PayOrder findById(@Param("id") long id);

    @Update(
            "UPDATE pay_order SET status = #{status}, paid_at = #{paidAt}, updated_at = CURRENT_TIMESTAMP "
                    + "WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING'")
    int updatePaidIfPending(
            @Param("id") long id, @Param("userId") long userId, @Param("status") String status, @Param("paidAt") java.time.LocalDateTime paidAt);

    @Delete("DELETE FROM pay_order WHERE id = #{id} AND user_id = #{userId}")
    /**
     * 删除 ByIdAndUserId。
     */
    int deleteByIdAndUserId(@Param("id") long id, @Param("userId") long userId);

    @Update(
            "UPDATE pay_order SET status = 'EXPIRED', updated_at = CURRENT_TIMESTAMP "
                    + "WHERE id = #{id} AND user_id = #{userId} AND status = 'PENDING'")
    /**
     * 更新 ExpireIfPending。
     */
    int updateExpireIfPending(@Param("id") long id, @Param("userId") long userId);

    /** 分页条件计数（与 {@link #listFilteredPage} 条件一致）。 */
    long countFiltered(
            @Param("userId") long userId,
            @Param("status") String status,
            @Param("q") String q,
            @Param("createdAfter") LocalDateTime createdAfter);

    /** 分页查询，按 id 倒序。 */
    List<PayOrder> listFilteredPage(
            @Param("userId") long userId,
            @Param("status") String status,
            @Param("q") String q,
            @Param("createdAfter") LocalDateTime createdAfter,
            @Param("offset") int offset,
            @Param("limit") int limit);
}
