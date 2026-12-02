package AlexeyKlimanov.com.github.HibernateRelease.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {
    private static final Logger LOG = LoggerFactory.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory(){
        if(sessionFactory == null){
            try{
                Configuration config = new Configuration().configure();
                Properties dbProps = new Properties();
                try(InputStream in = HibernateUtil.class.getClassLoader()
                                    .getResourceAsStream("db.properties")){
                                        if(in == null){
                                            throw new IllegalStateException("db.properties не найден");
                                        }
                                        dbProps.load(in);
                                    }
                                    config.addProperties(dbProps);

                sessionFactory = config.buildSessionFactory();
                LOG.info("SessionFactory успешно создана!");
            } catch (IOException e) {
                throw wrapAsIllegalState("Не удалось прочитать db.properties: файл отсутствует или недоступен",
                                    "Ошибка чтения конфигурации БД", e);
            } catch (HibernateException e) {
                throw wrapAsIllegalState("Ошибка конфигурации Hibernate (XML, маппинги, свойства)",
                                    "Ошибка инициализации Hibernate", e);
            }
        }
        return sessionFactory;
    }

    public static void close(){
        if(sessionFactory != null){
            sessionFactory.close();
            sessionFactory = null;
            LOG.info("SessionFactory закрыта!");
        }
    }

    private static IllegalStateException wrapAsIllegalState(String log, String exMessage, Exception e){
        LOG.error(log, e);
        return new IllegalStateException(exMessage, e);
    }
}
