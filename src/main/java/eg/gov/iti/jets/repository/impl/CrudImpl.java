/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eg.gov.iti.jets.repository.impl;

import eg.gov.iti.jets.config.ConnectionToDB;
import eg.gov.iti.jets.repository.Crud;

import javax.persistence.EntityManager;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.function.Supplier;

/**
 * @author lts
 */
public abstract class CrudImpl<T, R> implements Crud<T, R> {

    private final String typeName = getTypeName();

    @Override
    public List<T> findAll() {
        return (List<T>) getEntityManager().createQuery("from " + typeName).getResultList();
    }

    @Override
    public T findById(R id) {
        if (id == null) {
            return null;
        }
        try {
            return (T) getEntityManager().find(Class.forName(typeName), id);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public T update(T t) {
        return inTransaction(() -> getEntityManager().merge(t));
    }

    @Override
    public T save(T t) {
        return inTransaction(() -> {
            getEntityManager().persist(t);
            return t;
        });
    }

    @Override
    public void delete(T t) {
        inTransaction(() -> {
            EntityManager entityManager = getEntityManager();
            entityManager.remove(entityManager.contains(t) ? t : entityManager.merge(t));
            return null;
        });
    }

    protected <V> V inTransaction(Supplier<V> work) {
        return ConnectionToDB.getInstance().inTransaction(work);
    }

    private String getTypeName() {
        try {
            Type sooper = getClass().getGenericSuperclass();
            Type t = ((ParameterizedType) sooper).getActualTypeArguments()[0];
            return t.getTypeName();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * @return the EntityManager bound to the current request thread
     */
    public EntityManager getEntityManager() {
        return ConnectionToDB.getInstance().getEntityManager();
    }

}
