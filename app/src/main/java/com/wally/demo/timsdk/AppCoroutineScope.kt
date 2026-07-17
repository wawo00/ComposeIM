package com.wally.demo.timsdk

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlin.coroutines.CoroutineContext
/**
  * @author Wally(25054984)
  * @since 2026/6/30
  * @email wanlei@haier.com
  * @desciption 用于替代GlobalScope，可以取消的协程，注意不要跟ui进行关联
  */
object AppCoroutineScope :CoroutineScope{

    override val coroutineContext: CoroutineContext= SupervisorJob()+ Dispatchers.Main.immediate

}