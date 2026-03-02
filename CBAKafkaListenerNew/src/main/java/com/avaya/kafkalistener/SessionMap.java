/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.util.HashMap;

import com.avaya.kafkalistener.session.CBDetailBean;
import com.avaya.kafkalistener.session.SessionBean;

public class SessionMap {
	public static HashMap<String, SessionBean> sessionMap = new HashMap<String, SessionBean>();
	public static HashMap<String, CBDetailBean> cbDetails = new HashMap<String, CBDetailBean>();
	public static HashMap<String, SessionBean> sessionMap2 = new HashMap<String, SessionBean>();
	public static HashMap<String, CBDetailBean> cbDetails2 = new HashMap<String, CBDetailBean>();
}
