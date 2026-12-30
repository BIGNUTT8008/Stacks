# Newman execution log

All requests reached a live Spring Boot API using MySQL.

| # | Request | HTTP | Assertions passed |
|---|---|---|---|
|1|Start run and read dashboard|200|2|
|2|Create title|201|1|
|3|Duplicate ISBN|409|2|
|4|Find by author|200|2|
|5|Edit title|200|1|
|6|Read updated title|200|2|
|7|Register borrower|201|1|
|8|Register waiting reader|201|1|
|9|Invalid email|400|2|
|10|Search members|200|1|
|11|Read borrower|200|1|
|12|Add first copy|201|1|
|13|Add second copy|201|1|
|14|List inventory|200|2|
|15|Change shelf|200|2|
|16|Reject linked title deletion|409|2|
|17|Available title cannot be reserved|409|2|
|18|Reject early due date|400|2|
|19|Deactivate borrower|200|2|
|20|Reject inactive borrower|409|2|
|21|Reactivate borrower|200|1|
|22|Issue first copy|201|2|
|23|Verify issued copy|200|2|
|24|Prevent repeat issue|409|2|
|25|Prevent status bypass|409|2|
|26|Reject deactivation while open|409|2|
|27|Extend due date|200|1|
|28|Read loan|200|2|
|29|List member loans|200|1|
|30|Overdue report|200|2|
|31|Normal return|200|2|
|32|Available after return|200|2|
|33|Reject second return|409|2|
|34|Retain loan history|409|2|
|35|Issue again|201|1|
|36|Damaged return|200|1|
|37|Verify maintenance|200|2|
|38|Issue remaining copy|201|1|
|39|Reject invalid expiry|400|2|
|40|Reserve unavailable title|201|2|
|41|Reject duplicate request|409|2|
|42|Member history|200|2|
|43|Title history|200|2|
|44|Extend expiry|200|1|
|45|Queue second reader|201|1|
|46|Free second copy|200|1|
|47|Reject queue jumping|409|2|
|48|Fulfill first request|200|2|
|49|Read fulfilled request|200|2|
|50|Cancel second request|200|2|
|51|Retain reservation history|409|2|
|52|Retain copy history|409|2|
|53|Retain member history|409|2|
|54|Add unused copy|201|1|
|55|Delete unused copy|204|1|
|56|Add unused member|201|1|
|57|Delete unused member|204|1|
|58|Add unused title|201|1|
|59|Delete unused title|204|1|
|60|Verify removed title|404|2|

60 requests, 97 assertions, 0 failures.
