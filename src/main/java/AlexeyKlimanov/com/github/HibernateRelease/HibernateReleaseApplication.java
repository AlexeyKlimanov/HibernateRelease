package AlexeyKlimanov.com.github.HibernateRelease;

import java.util.List;

import org.hibernate.SessionFactory;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDao;
import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDaoRelease;
import AlexeyKlimanov.com.github.HibernateRelease.entity.User;
import AlexeyKlimanov.com.github.HibernateRelease.exception.DataAccessException;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateExecutor;
import AlexeyKlimanov.com.github.HibernateRelease.util.HibernateUtil;

public class HibernateReleaseApplication {
	public static void main(String[] args) {
		try(SessionFactory factory = HibernateUtil.getSessionFactory()){
			HibernateExecutor executor = new HibernateExecutor(factory);
			UserDao userDao = new UserDaoRelease(executor);

			User user = User.builder()
				.name("Алексей")
				.email("mine@test.com")
				.age(23)
				.build();

			try{
				System.out.println("Сохранён пользователь с id: " + userDao.save(user).getId());
				
				userDao.findById(user.getId()).ifPresentOrElse(
						u -> userOut(u),
						() -> System.out.println("Пользователь не найден!")
				);

				user.setName("Лёха");
				user.setEmail("leha@sovsem_ne_ploho.ru");
				userDao.update(user);

				System.out.println("Пользователи с именем Алексей:");
				listUsersOut(userDao.findByName("Алексей"));
				
				System.out.println("Все пользователи:");
				listUsersOut(userDao.findAll());
				
				userDao.delete(user);
				System.out.println("Все пользователи:");
				listUsersOut(userDao.findAll());
			} catch(DataAccessException dae){
				System.err.println("Ошибка транзакции: " + dae.getMessage());
			}
		} finally{
			HibernateUtil.close();
		}
	}

	private static void userOut(User user){
		System.out.println("Найден пользователь:" + 
							"\nid: " + user.getId() +
							"\nимя: " + user.getName() +
							"\nпочта: " + user.getEmail() +
							"\nвозраст: " + user.getAge() +
							"\nдата создания: " + user.getCreatedAt());
	}

	private static void listUsersOut(List<User> users){
		if(users.isEmpty()){
			System.out.println("База данных пуста!");
		} else{
			users.forEach(u -> userOut(u));
		}
	}
}
