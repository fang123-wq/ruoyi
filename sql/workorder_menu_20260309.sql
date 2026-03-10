insert into sys_menu values('2000', '运维管理', '0', '5', 'maintenance', '', '', '', 1, 0, 'M', '0', '0', '', 'job', 'admin', sysdate(), '', null, '运维管理目录');
insert into sys_menu values('2001', '维修工单', '2000', '1', 'workorder', 'maintenance/workorder/index', '', '', 1, 0, 'C', '0', '0', 'maintenance:workorder:list', 'form', 'admin', sysdate(), '', null, '维修工单菜单');
insert into sys_menu values('2002', '工单查询', '2001', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'maintenance:workorder:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2003', '工单分配', '2001', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'maintenance:workorder:assign', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2004', '工单编辑', '2001', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'maintenance:workorder:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2005', '工单关闭', '2001', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'maintenance:workorder:close', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('2006', '工单导出', '2001', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'maintenance:workorder:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_role_menu values ('2', '2000');
insert into sys_role_menu values ('2', '2001');
insert into sys_role_menu values ('2', '2002');
insert into sys_role_menu values ('2', '2003');
insert into sys_role_menu values ('2', '2004');
insert into sys_role_menu values ('2', '2005');
insert into sys_role_menu values ('2', '2006');
