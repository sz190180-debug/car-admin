import ipaddress
import pymysql
from pymysql.err import OperationalError, ProgrammingError

# -------------------------- 配置参数 --------------------------
# 数据库连接配置（请根据实际情况修改）
DB_CONFIG = {
    'host': '111.0.91.143',
    'port': 3308,
    'user': 'root',
    'password': '123456',
    'database': 'car_admin',
    'charset': 'utf8mb4'
}

# IP地址池配置
START_CIDR = "10.8.20.0"    # 起始IP
END_CIDR = "10.8.255.255"   # 结束IP
SUBNET_MASK = 30            # 子网掩码（/30）
# ---------------------------------------------------------------

def create_ip_table(conn):
    """创建IP分配表（如果不存在）"""
    create_table_sql = """
                       CREATE TABLE IF NOT EXISTS ip_allocation (
                                                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                                                    ip VARCHAR(15) NOT NULL COMMENT '可用主机IP',
                           ip_gateway VARCHAR(15) NOT NULL COMMENT '网关IP',
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           UNIQUE KEY uk_ip (ip),
                           UNIQUE KEY uk_gateway (ip_gateway)
                           ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IP地址分配表'; \
                       """
    try:
        with conn.cursor() as cursor:
            cursor.execute(create_table_sql)
        conn.commit()
        print("数据表创建成功（或已存在）")
    except ProgrammingError as e:
        print(f"创建表失败：{e}")
        conn.rollback()
        raise

def generate_ip_pairs():
    """生成IP和网关对（/30掩码，网关为奇数，可用IP为偶数）"""
    ip_pairs = []

    # 转换起始和结束IP为整数，便于遍历
    start_ip = int(ipaddress.IPv4Address(START_CIDR))
    end_ip = int(ipaddress.IPv4Address(END_CIDR))

    # /30掩码每个网段包含4个IP：网络地址（x）、网关（x+1）、可用IP（x+2）、广播地址（x+3）
    # 遍历所有符合条件的/30网段（网络地址必须是4的倍数）
    for network_addr_int in range(start_ip, end_ip - 3 + 1, 4):
        # 验证网络地址是否在可用范围内
        if network_addr_int + 3 > end_ip:
            break

        # 网关：网络地址+1（奇数），可用IP：网络地址+2（偶数）
        gateway = ipaddress.IPv4Address(network_addr_int + 1)
        usable_ip = ipaddress.IPv4Address(network_addr_int + 2)

        ip_pairs.append({
            'ip': str(usable_ip),
            'ip_gateway': str(gateway)
        })

    return ip_pairs

def batch_insert_to_db(conn, ip_pairs):
    """批量插入IP对到数据库"""
    if not ip_pairs:
        print("没有可插入的IP数据")
        return

    insert_sql = """
                 INSERT INTO t_vpn_ip (ip, ip_gateway)
                 VALUES (%s, %s)
                ;
                 """

    # 准备插入数据（元组列表）
    data = [(pair['ip'], pair['ip_gateway']) for pair in ip_pairs]

    try:
        with conn.cursor() as cursor:
            # 批量执行（每次插入1000条，避免内存占用过大）
            batch_size = 1000
            for i in range(0, len(data), batch_size):
                batch_data = data[i:i+batch_size]
                cursor.executemany(insert_sql, batch_data)
        conn.commit()
        print(f"成功插入 {len(data)} 条IP分配记录")
    except OperationalError as e:
        print(f"插入数据库失败：{e}")
        conn.rollback()
        raise

def main():
    # 1. 连接数据库
    try:
        conn = pymysql.connect(**DB_CONFIG)
        print("数据库连接成功")
    except OperationalError as e:
        print(f"数据库连接失败：{e}")
        return

    try:
        # 2. 创建数据表
        create_ip_table(conn)

        # 3. 生成IP和网关对
        print("开始生成IP地址对...")
        ip_pairs = generate_ip_pairs()
        print(f"生成完成，共 {len(ip_pairs)} 对IP地址")

        # 4. 批量插入数据库
        batch_insert_to_db(conn, ip_pairs)

    finally:
        # 关闭数据库连接
        conn.close()
        print("数据库连接已关闭")

if __name__ == "__main__":
    main()