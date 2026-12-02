package AlexeyKlimanov.com.github.HibernateRelease.util;

import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import AlexeyKlimanov.com.github.HibernateRelease.dao.UserDaoRelease;
import AlexeyKlimanov.com.github.HibernateRelease.exception.DataAccessException;

public class HibernateExecutor {
    private static final Logger LOG = LoggerFactory.getLogger(UserDaoRelease.class);
    private final SessionFactory sessionFactory;

    public HibernateExecutor(SessionFactory sessionFactory){
        this.sessionFactory = sessionFactory;
    }

    public <T> T inTransaction(String operation, Function<Session, T> work){
        try(Session session = sessionFactory.openSession()){
            Transaction trans = session.beginTransaction();
            try{
                T result = work.apply(session);
                trans.commit();
                return result;
            } catch(RuntimeException e){
                if(trans.isActive()){
                    LOG.warn("Откат транзакции: {}", operation);
                    trans.rollback();
                }
                throw e;
            }
        } catch(RuntimeException e){
            throw wrapAsDataAccess(operation, e);
        }
    }

    public <T> T inSession(String operation, Function<Session, T> work){
        try(Session session = sessionFactory.openSession()){
            return work.apply(session);
        } catch(RuntimeException e){
            throw wrapAsDataAccess(operation, e);
        }
    }

    private RuntimeException wrapAsDataAccess(String operation, RuntimeException e){
        LOG.error("Ошибка при операции: {}", operation, e);
        return new DataAccessException("Не удалось выполнить операцию: " + operation, e);
    }
}
