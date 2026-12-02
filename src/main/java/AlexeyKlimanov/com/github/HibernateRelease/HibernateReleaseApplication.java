package AlexeyKlimanov.com.github.HibernateRelease;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDao;
import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDaoRelease;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateExecutor;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateUtil;

public class HibernateReleaseApplication {
	public static void main(String[] args) {
		HibernateExecutor executor = new HibernateExecutor(HibernateUtil.getSessionFactory());
		UserDao userDao = new UserDaoRelease(executor);
		try {
			new ConsoleApp(userDao).run();
		} finally {
			HibernateUtil.close();
		}
	}

}
